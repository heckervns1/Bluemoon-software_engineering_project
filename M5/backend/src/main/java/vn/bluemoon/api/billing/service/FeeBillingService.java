package vn.bluemoon.api.billing.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.bluemoon.api.billing.BillingBusinessException;
import vn.bluemoon.api.billing.domain.*;
import vn.bluemoon.api.billing.dto.BillingDtos.*;
import vn.bluemoon.api.billing.repository.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

@Service
public class FeeBillingService {

    public static final String ALLOWED_QR_METHOD = "STATIC_QR";

    private final FeeTypeRepository feeTypes;
    private final FeeRateRepository feeRates;
    private final BillingPeriodRepository periods;
    private final ChargeRepository charges;
    private final ChargeResidentRepository chargeResidents;
    private final PaymentRepository payments;
    private final PaymentAllocationRepository allocations;
    private final M2SourceDataReader m2Reader;
    private final String configuredQrAccountInfo;

    public FeeBillingService(
            FeeTypeRepository feeTypes,
            FeeRateRepository feeRates,
            BillingPeriodRepository periods,
            ChargeRepository charges,
            ChargeResidentRepository chargeResidents,
            PaymentRepository payments,
            PaymentAllocationRepository allocations,
            M2SourceDataReader m2Reader,
            @Value("${bluemoon.payment.qr-info:BLUEMOON-SINGLE-QR-DEMO}") String configuredQrAccountInfo) {
        this.feeTypes = feeTypes;
        this.feeRates = feeRates;
        this.periods = periods;
        this.charges = charges;
        this.chargeResidents = chargeResidents;
        this.payments = payments;
        this.allocations = allocations;
        this.m2Reader = m2Reader;
        this.configuredQrAccountInfo = configuredQrAccountInfo;
    }

    @Transactional(readOnly = true)
    public List<FeeType> listFeeTypes() {
        return feeTypes.findAll();
    }

    // Danh sách toàn bộ đơn giá (cả đơn giá đã bị thay thế) để giao diện hiển thị
    @Transactional(readOnly = true)
    public List<FeeRateResponse> listFeeRates() {
        return feeRates.findAll().stream()
                .map(this::toFeeRateResponse)
                .sorted(Comparator.comparing(FeeRateResponse::feeTypeCode)
                        .thenComparing(r -> r.vehicleType() == null ? "" : r.vehicleType())
                        .thenComparing(FeeRateResponse::effectiveFrom, Comparator.reverseOrder())
                        .thenComparing(FeeRateResponse::id, Comparator.reverseOrder()))
                .toList();
    }

    @Transactional
    public FeeRateResponse createFeeRate(CreateFeeRateRequest req) {
        FeeType type = feeTypes.findByCode(req.feeTypeCode().trim().toUpperCase(Locale.ROOT))
                .orElseThrow(() -> new BillingBusinessException(HttpStatus.NOT_FOUND, "FEE_TYPE_NOT_FOUND", "Không tìm thấy loại khoản thu."));

        if (req.effectiveTo() != null && req.effectiveTo().isBefore(req.effectiveFrom())) {
            throw new BillingBusinessException(HttpStatus.BAD_REQUEST, "INVALID_DATE_RANGE", "Ngày kết thúc hiệu lực không được trước ngày bắt đầu.");
        }

        String normalizedVehicle = req.vehicleType() != null && !req.vehicleType().isBlank()
                ? req.vehicleType().trim().toUpperCase(Locale.ROOT)
                : null;

        // Đóng hiệu lực các rate cũ cùng loại (và cùng loại xe nếu là phí gửi xe) để bảo đảm snapshot lịch sử (BR-04)
        // Thay thế MỌI đơn giá ACTIVE cùng loại (kể cả đơn giá bắt đầu sau ngày hiệu lực mới),
        // để mỗi loại phí / loại xe chỉ còn một đơn giá ACTIVE.
        LocalDate dayBefore = req.effectiveFrom().minusDays(1);
        List<FeeRate> existing = feeRates.findAllActiveByFeeType(type.getId());
        for (FeeRate old : existing) {
            if (Objects.equals(old.getVehicleType(), normalizedVehicle)) {
                // Chỉ cắt ngày kết thúc khi đơn giá cũ bắt đầu trước ngày hiệu lực mới,
                // tránh khoảng hiệu lực vô lý kiểu 01/12 – 30/11.
                if (old.getEffectiveFrom().isBefore(req.effectiveFrom())
                        && (old.getEffectiveTo() == null || !old.getEffectiveTo().isBefore(req.effectiveFrom()))) {
                    old.setEffectiveTo(dayBefore);
                }
                old.setStatus("SUPERSEDED");
                feeRates.save(old);
            }
        }

        FeeRate saved = feeRates.save(new FeeRate(
                type,
                normalizedVehicle,
                req.unit().trim(),
                req.amountVnd(),
                req.effectiveFrom(),
                req.effectiveTo()
        ));

        return toFeeRateResponse(saved);
    }

    @Transactional
    public BillingPeriodResponse createBillingPeriod(CreateBillingPeriodRequest req, Long actorUserId) {
        if (req.endsOn().isBefore(req.startsOn())) {
            throw new BillingBusinessException(HttpStatus.BAD_REQUEST, "INVALID_DATE_RANGE", "Ngày kết thúc kỳ thu không được trước ngày bắt đầu.");
        }

        FeeType type = feeTypes.findByCode(req.feeTypeCode().trim().toUpperCase(Locale.ROOT))
                .orElseThrow(() -> new BillingBusinessException(HttpStatus.NOT_FOUND, "FEE_TYPE_NOT_FOUND", "Không tìm thấy loại khoản thu."));

        if (periods.existsByNameAndFeeTypeId(req.name().trim(), type.getId())) {
            throw new BillingBusinessException(HttpStatus.CONFLICT, "DUPLICATE_BILLING_PERIOD", "Kỳ thu với tên và loại khoản thu này đã tồn tại.");
        }

        BillingPeriod saved = periods.save(new BillingPeriod(
                req.name().trim(),
                type,
                req.startsOn(),
                req.endsOn(),
                actorUserId
        ));

        return new BillingPeriodResponse(
                saved.getId(), saved.getName(), type.getCode(), type.getName(),
                saved.getStartsOn(), saved.getEndsOn(), saved.getStatus()
        );
    }

    @Transactional(readOnly = true)
    public List<BillingPeriodResponse> listBillingPeriods() {
        return periods.findAll(Sort.by(Sort.Direction.DESC, "startsOn")).stream()
                .map(p -> new BillingPeriodResponse(
                        p.getId(), p.getName(),
                        p.getFeeType().getCode(), p.getFeeType().getName(),
                        p.getStartsOn(), p.getEndsOn(), p.getStatus()))
                .toList();
    }

    // Đóng kỳ thu: sau khi đóng không lập thêm khoản phải thu, không sửa chỉ số của kỳ.
    // Các khoản còn nợ của kỳ vẫn ghi nhận thanh toán bình thường.
    @Transactional
    public BillingPeriodResponse closeBillingPeriod(Long periodId) {
        BillingPeriod period = periods.findById(periodId)
                .orElseThrow(() -> new BillingBusinessException(HttpStatus.NOT_FOUND, "PERIOD_NOT_FOUND", "Không tìm thấy kỳ thu."));
        if ("CLOSED".equalsIgnoreCase(period.getStatus())) {
            throw new BillingBusinessException(HttpStatus.CONFLICT, "PERIOD_ALREADY_CLOSED", "Kỳ thu này đã được đóng trước đó.");
        }
        period.setStatus("CLOSED");
        BillingPeriod saved = periods.save(period);
        return new BillingPeriodResponse(
                saved.getId(), saved.getName(), saved.getFeeType().getCode(), saved.getFeeType().getName(),
                saved.getStartsOn(), saved.getEndsOn(), saved.getStatus()
        );
    }

    @Transactional
    public GenerateChargesResponse generateChargesForPeriod(Long periodId, GenerateChargesRequest req, Long actorUserId) {
        BillingPeriod period = periods.findById(periodId)
                .orElseThrow(() -> new BillingBusinessException(HttpStatus.NOT_FOUND, "PERIOD_NOT_FOUND", "Không tìm thấy kỳ thu."));

        if ("CLOSED".equalsIgnoreCase(period.getStatus())) {
            throw new BillingBusinessException(HttpStatus.CONFLICT, "PERIOD_CLOSED", "Kỳ thu đã đóng, không thể lập thêm khoản phải thu.");
        }

        FeeType feeType = period.getFeeType();
        LocalDate effectiveDate = period.getStartsOn();
        LocalDate runDate = (req != null && req.runDate() != null) ? req.runDate() : period.getEndsOn();
        Map<Long, Long> voluntaryMap = (req != null && req.voluntaryAmountsByHousehold() != null)
                ? req.voluntaryAmountsByHousehold()
                : Collections.emptyMap();

        List<FeeRate> activeRates = feeRates.findActiveRates(feeType.getId(), effectiveDate);
        if (feeType.getCalculationBasis() != CalculationBasis.VOLUNTARY && activeRates.isEmpty()) {
            throw new BillingBusinessException(HttpStatus.BAD_REQUEST, "MISSING_FEE_RATE",
                    "Chưa cấu hình đơn giá hiệu lực cho loại khoản thu: " + feeType.getCode());
        }

        List<M2SourceDataReader.ActiveHousehold> households = m2Reader.findActiveHouseholds();
        List<ChargeItemResponse> createdItems = new ArrayList<>();
        List<String> skippedWarnings = new ArrayList<>();
        long totalDue = 0L;

        for (M2SourceDataReader.ActiveHousehold hh : households) {
            if (charges.existsByHouseholdIdAndFeeTypeIdAndPeriodId(hh.householdId(), feeType.getId(), period.getId())) {
                throw new BillingBusinessException(HttpStatus.CONFLICT, "CHARGES_ALREADY_GENERATED",
                        "Khoản phải thu cho kỳ này đã được lập trước đó (chống lập trùng AC-07).");
            }

            switch (feeType.getCalculationBasis()) {
                case PER_PERSON -> {
                    // BR-01: Phí vệ sinh 72.000 VND/người/năm, không prorata, không trùng cùng người/năm
                    FeeRate rate = activeRates.get(0);
                    int billingYear = period.getStartsOn().getYear();
                    List<Long> candidatePersonIds = m2Reader.findEligibleSanitationPersonIds(
                            hh.householdId(), period.getStartsOn(), period.getEndsOn(), runDate);

                    List<Long> unbilledPersons = candidatePersonIds.stream()
                            .filter(pid -> !chargeResidents.existsByIdPersonIdAndIdFeeTypeIdAndIdBillingYear(pid, feeType.getId(), billingYear))
                            .toList();

                    if (unbilledPersons.isEmpty()) {
                        skippedWarnings.add("Hộ " + hh.householdCode() + ": không có nhân khẩu mới đủ điều kiện thu vệ sinh năm " + billingYear);
                        continue;
                    }

                    long amount = unbilledPersons.size() * rate.getAmountVnd();
                    Charge charge = charges.save(new Charge(
                            hh.householdId(), feeType, period, rate.getId(), null,
                            BigDecimal.valueOf(unbilledPersons.size()), rate.getAmountVnd(), amount, actorUserId
                    ));

                    for (Long personId : unbilledPersons) {
                        chargeResidents.save(new ChargeResident(
                                new ChargeResidentId(personId, feeType.getId(), billingYear),
                                charge.getId(),
                                rate.getAmountVnd()
                        ));
                    }

                    totalDue += amount;
                    createdItems.add(toChargeItemResponse(charge));
                }
                case PER_AREA -> {
                    // BR-03: Diện tích (m2) * đơn giá snapshot
                    FeeRate rate = activeRates.get(0);
                    if (hh.areaM2() == null || hh.areaM2().compareTo(BigDecimal.ZERO) <= 0) {
                        skippedWarnings.add("Căn hộ " + hh.apartmentCode() + ": diện tích không hợp lệ.");
                        continue;
                    }
                    long amount = hh.areaM2()
                            .multiply(BigDecimal.valueOf(rate.getAmountVnd()))
                            .setScale(0, RoundingMode.HALF_UP)
                            .longValueExact();

                    Charge charge = charges.save(new Charge(
                            hh.householdId(), feeType, period, rate.getId(), null,
                            hh.areaM2(), rate.getAmountVnd(), amount, actorUserId
                    ));
                    totalDue += amount;
                    createdItems.add(toChargeItemResponse(charge));
                }
                case PER_VEHICLE -> {
                    // BR-03: Số xe theo loại (MOTORBIKE / CAR) * đơn giá từng loại
                    Map<String, Long> vehicleCounts = m2Reader.countActiveVehiclesByType(hh.householdId());
                    if (vehicleCounts.isEmpty()) {
                        skippedWarnings.add("Hộ " + hh.householdCode() + ": không có phương tiện đăng ký.");
                        continue;
                    }
                    long totalVehicleFee = 0L;
                    long totalVehicles = 0L;
                    Long primaryRateId = null;

                    for (Map.Entry<String, Long> entry : vehicleCounts.entrySet()) {
                        String vType = entry.getKey();
                        long count = entry.getValue();
                        FeeRate vRate = activeRates.stream()
                                .filter(r -> vType.equalsIgnoreCase(r.getVehicleType()))
                                .findFirst()
                                .orElseThrow(() -> new BillingBusinessException(HttpStatus.BAD_REQUEST, "MISSING_VEHICLE_RATE",
                                        "Thiếu đơn giá cho loại phương tiện: " + vType));
                        if (primaryRateId == null) primaryRateId = vRate.getId();
                        totalVehicleFee += count * vRate.getAmountVnd();
                        totalVehicles += count;
                    }

                    long unitSnapshot = totalVehicles > 0 ? (totalVehicleFee / totalVehicles) : 0L;
                    Charge charge = charges.save(new Charge(
                            hh.householdId(), feeType, period, primaryRateId, null,
                            BigDecimal.valueOf(totalVehicles), unitSnapshot, totalVehicleFee, actorUserId
                    ));
                    totalDue += totalVehicleFee;
                    createdItems.add(toChargeItemResponse(charge));
                }
                case PER_USAGE -> {
                    // BR-05: (Chỉ số mới - chỉ số trước) * đơn giá cấu hình
                    FeeRate rate = activeRates.get(0);
                    Optional<M2SourceDataReader.MeterReadingRow> readingOpt = m2Reader.findMeterReading(
                            hh.apartmentId(), feeType.getId(), period.getId());

                    if (readingOpt.isEmpty()) {
                        skippedWarnings.add("Căn hộ " + hh.apartmentCode() + ": thiếu chỉ số điện/nước trong kỳ.");
                        continue;
                    }

                    M2SourceDataReader.MeterReadingRow reading = readingOpt.get();
                    BigDecimal consumption = reading.currentValue().subtract(reading.previousValue());
                    if (consumption.compareTo(BigDecimal.ZERO) < 0) {
                        throw new BillingBusinessException(HttpStatus.BAD_REQUEST, "INVALID_METER_READING",
                                "Chỉ số mới nhỏ hơn chỉ số cũ tại căn hộ " + hh.apartmentCode());
                    }

                    long amount = consumption
                            .multiply(BigDecimal.valueOf(rate.getAmountVnd()))
                            .setScale(0, RoundingMode.HALF_UP)
                            .longValueExact();

                    Charge charge = charges.save(new Charge(
                            hh.householdId(), feeType, period, rate.getId(), reading.id(),
                            consumption, rate.getAmountVnd(), amount, actorUserId
                    ));
                    totalDue += amount;
                    createdItems.add(toChargeItemResponse(charge));
                }
                case VOLUNTARY -> {
                    // BR-02 & FR-14: Đóng góp tự nguyện nhập theo hộ, không áp mức mặc định
                    Long customAmount = voluntaryMap.get(hh.householdId());
                    if (customAmount == null || customAmount <= 0) {
                        skippedWarnings.add("Hộ " + hh.householdCode() + ": chưa nhập mức đóng góp tự nguyện.");
                        continue;
                    }
                    Charge charge = charges.save(new Charge(
                            hh.householdId(), feeType, period, null, null,
                            BigDecimal.ONE, customAmount, customAmount, actorUserId
                    ));
                    totalDue += customAmount;
                    createdItems.add(toChargeItemResponse(charge));
                }
            }
        }

        return new GenerateChargesResponse(period.getId(), createdItems.size(), totalDue, createdItems, skippedWarnings);
    }

    @Transactional
    public PaymentResponse recordPayment(RecordPaymentRequest req, Long actorUserId) {
        // BR-06: Chỉ chấp nhận duy nhất kênh QR đã cấu hình
        if (!ALLOWED_QR_METHOD.equalsIgnoreCase(req.method().trim())) {
            throw new BillingBusinessException(HttpStatus.BAD_REQUEST, "INVALID_PAYMENT_METHOD",
                    "Hệ thống chỉ chấp nhận thanh toán qua kênh QR duy nhất (" + ALLOWED_QR_METHOD + ").");
        }

        Charge charge = charges.findById(req.chargeId())
                .orElseThrow(() -> new BillingBusinessException(HttpStatus.NOT_FOUND, "CHARGE_NOT_FOUND", "Không tìm thấy khoản phải thu."));

        long alreadyAllocated = charges.sumAllocatedByChargeId(charge.getId());
        long remainingBalance = charge.getAmountDueVnd() - alreadyAllocated;

        if (remainingBalance <= 0 || "PAID".equalsIgnoreCase(charge.getStatus())) {
            throw new BillingBusinessException(HttpStatus.CONFLICT, "CHARGE_ALREADY_PAID", "Khoản phải thu này đã được thanh toán hoàn tất.");
        }

        // BR-06 & AC-05: Phải khớp chính xác 100% số dư còn lại (từ chối trả thiếu, trả thừa, trả một phần)
        if (req.receivedAmountVnd() != remainingBalance) {
            throw new BillingBusinessException(HttpStatus.BAD_REQUEST, "EXACT_AMOUNT_REQUIRED",
                    "Số tiền xác nhận (" + req.receivedAmountVnd() + " VND) phải bằng chính xác số dư phải nộp (" + remainingBalance + " VND).");
        }

        Payment payment = payments.save(new Payment(
                charge.getHouseholdId(),
                req.receivedAmountVnd(),
                ALLOWED_QR_METHOD,
                req.reference(),
                actorUserId
        ));

        allocations.save(new PaymentAllocation(
                new PaymentAllocationId(payment.getId(), charge.getId()),
                req.receivedAmountVnd()
        ));

        charge.setStatus("PAID");
        charges.save(charge);

        return new PaymentResponse(
                payment.getId(),
                payment.getHouseholdId(),
                charge.getId(),
                payment.getReceivedAmountVnd(),
                payment.getMethod(),
                payment.getReference(),
                payment.getReceivedAt(),
                payment.getRecordedBy(),
                configuredQrAccountInfo
        );
    }

    @Transactional(readOnly = true)
    public List<ChargeItemResponse> listCharges(Long periodId, Long householdId) {
        List<Charge> list;
        if (periodId != null) {
            list = charges.findByPeriodId(periodId);
        } else if (householdId != null) {
            list = charges.findByHouseholdId(householdId);
        } else {
            list = charges.findAll();
        }
        return list.stream().map(this::toChargeItemResponse).toList();
    }

    @Transactional(readOnly = true)
    public PeriodSummaryResponse getPeriodSummary(Long periodId) {
        BillingPeriod period = periods.findById(periodId)
                .orElseThrow(() -> new BillingBusinessException(HttpStatus.NOT_FOUND, "PERIOD_NOT_FOUND", "Không tìm thấy kỳ thu."));

        List<Charge> periodCharges = charges.findByPeriodId(periodId);
        long totalDue = 0L;
        long totalCollected = 0L;
        long paidHouseholds = 0L;

        for (Charge c : periodCharges) {
            long allocated = charges.sumAllocatedByChargeId(c.getId());
            totalDue += c.getAmountDueVnd();
            totalCollected += allocated;
            if (allocated >= c.getAmountDueVnd() && c.getAmountDueVnd() > 0) {
                paidHouseholds++;
            }
        }

        return new PeriodSummaryResponse(
                period.getId(),
                period.getName(),
                period.getFeeType().getCode(),
                periodCharges.size(),
                paidHouseholds,
                totalDue,
                totalCollected,
                totalDue - totalCollected
        );
    }

    private ChargeItemResponse toChargeItemResponse(Charge c) {
        long allocated = charges.sumAllocatedByChargeId(c.getId());
        return new ChargeItemResponse(
                c.getId(),
                c.getHouseholdId(),
                c.getFeeType().getCode(),
                c.getPeriod().getId(),
                c.getQuantity(),
                c.getUnitRateSnapshotVnd(),
                c.getAmountDueVnd(),
                allocated,
                c.getAmountDueVnd() - allocated,
                c.getStatus()
        );
    }

    private FeeRateResponse toFeeRateResponse(FeeRate r) {
        return new FeeRateResponse(
                r.getId(),
                r.getFeeType().getCode(),
                r.getVehicleType(),
                r.getUnit(),
                r.getAmountVnd(),
                r.getEffectiveFrom(),
                r.getEffectiveTo(),
                r.getStatus()
        );
    }
}