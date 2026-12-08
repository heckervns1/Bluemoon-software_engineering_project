package vn.bluemoon.api.meter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import vn.bluemoon.api.apartment.ApartmentRepository;
import vn.bluemoon.api.auth.AppUser;
import vn.bluemoon.api.common.ConflictException;
import vn.bluemoon.api.common.ResourceNotFoundException;

@Service
@Transactional(readOnly = true)
public class MeterReadingService {

    private final MeterReadingRepository meterReadingRepository;
    private final ApartmentRepository apartmentRepository;
    private final EntityManager entityManager;

    public MeterReadingService(
            MeterReadingRepository meterReadingRepository,
            ApartmentRepository apartmentRepository,
            EntityManager entityManager) {
        this.meterReadingRepository = meterReadingRepository;
        this.apartmentRepository = apartmentRepository;
        this.entityManager = entityManager;
    }

    public List<MeterReadingResponse> findAll(Long periodId, Long apartmentId) {
        List<MeterReading> list;
        if (periodId != null && apartmentId != null) {
            list = meterReadingRepository.findByPeriodIdOrderByApartmentIdAscFeeTypeIdAsc(periodId)
                    .stream()
                    .filter(r -> apartmentId.equals(r.getApartmentId()))
                    .toList();
        } else if (periodId != null) {
            list = meterReadingRepository.findByPeriodIdOrderByApartmentIdAscFeeTypeIdAsc(periodId);
        } else if (apartmentId != null) {
            list = meterReadingRepository.findByApartmentIdOrderByPeriodIdDescFeeTypeIdAsc(apartmentId);
        } else {
            list = meterReadingRepository.findAllByOrderByIdDesc();
        }
        return list.stream().map(MeterReadingResponse::from).toList();
    }

    public MeterReadingResponse findById(Long id) {
        MeterReading reading = meterReadingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Meter reading not found: " + id));
        return MeterReadingResponse.from(reading);
    }

    @Transactional
    public MeterReadingResponse create(MeterReadingRequest request) {
        validateReferencesAndRules(
                request.apartmentId(),
                request.feeTypeId(),
                request.periodId(),
                null,
                false);
        validateValues(request.previousValue(), request.currentValue());

        if (meterReadingRepository.existsByApartmentIdAndFeeTypeIdAndPeriodId(
                request.apartmentId(), request.feeTypeId(), request.periodId())) {
            throw new ConflictException(
                    "Meter reading already exists for this apartment, fee type, and billing period.");
        }

        MeterReading reading = new MeterReading();
        reading.setApartmentId(request.apartmentId());
        reading.setFeeTypeId(request.feeTypeId());
        reading.setPeriodId(request.periodId());
        reading.setPreviousValue(request.previousValue());
        reading.setCurrentValue(request.currentValue());
        reading.setReadAt(request.readAt() != null ? request.readAt() : LocalDate.now());
        reading.setRecordedBy(currentUserId());

        return MeterReadingResponse.from(meterReadingRepository.save(reading));
    }

    @Transactional
    public MeterReadingResponse update(Long id, MeterReadingRequest request) {
        MeterReading reading = meterReadingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Meter reading not found: " + id));

        validateReferencesAndRules(
                request.apartmentId(),
                request.feeTypeId(),
                request.periodId(),
                reading,
                true);
        validateValues(request.previousValue(), request.currentValue());

        if (meterReadingRepository.existsByApartmentIdAndFeeTypeIdAndPeriodIdAndIdNot(
                request.apartmentId(), request.feeTypeId(), request.periodId(), id)) {
            throw new ConflictException(
                    "Another meter reading already exists for this apartment, fee type, and billing period.");
        }

        reading.setApartmentId(request.apartmentId());
        reading.setFeeTypeId(request.feeTypeId());
        reading.setPeriodId(request.periodId());
        reading.setPreviousValue(request.previousValue());
        reading.setCurrentValue(request.currentValue());
        if (request.readAt() != null) {
            reading.setReadAt(request.readAt());
        }
        reading.setRecordedBy(currentUserId());

        return MeterReadingResponse.from(meterReadingRepository.save(reading));
    }

    private void validateReferencesAndRules(
            Long apartmentId,
            Long feeTypeId,
            Long periodId,
            MeterReading existingReading,
            boolean isUpdate) {
        if (!apartmentRepository.existsById(apartmentId)) {
            throw new ResourceNotFoundException("Apartment not found: " + apartmentId);
        }

        List<?> feeTypes = entityManager
                .createNativeQuery("SELECT calculation_basis FROM fee_types WHERE id = :id")
                .setParameter("id", feeTypeId)
                .getResultList();
        if (feeTypes.isEmpty()) {
            throw new ResourceNotFoundException("Fee type not found: " + feeTypeId);
        }
        String calculationBasis = feeTypes.get(0) != null ? feeTypes.get(0).toString() : "";
        if (!"PER_USAGE".equalsIgnoreCase(calculationBasis.trim())) {
            throw new IllegalArgumentException("Fee type calculation basis must be PER_USAGE.");
        }

        List<?> periods = entityManager
                .createNativeQuery("SELECT status FROM billing_periods WHERE id = :id")
                .setParameter("id", periodId)
                .getResultList();
        if (periods.isEmpty()) {
            throw new ResourceNotFoundException("Billing period not found: " + periodId);
        }
        String periodStatus = periods.get(0) != null ? periods.get(0).toString() : "";
        if ("CLOSED".equalsIgnoreCase(periodStatus.trim())) {
            throw new ConflictException("Billing period is CLOSED; cannot create or update meter reading.");
        }

        if (isUpdate && existingReading != null) {
            Number chargeCount = (Number) entityManager
                    .createNativeQuery("""
                            SELECT COUNT(1)
                            FROM charges c
                            LEFT JOIN households h ON h.id = c.household_id
                            WHERE c.meter_reading_id = :readingId
                               OR (
                                   c.fee_type_id = :feeTypeId
                                   AND c.period_id = :periodId
                                   AND h.apartment_id = :apartmentId
                               )
                            """)
                    .setParameter("readingId", existingReading.getId())
                    .setParameter("feeTypeId", existingReading.getFeeTypeId())
                    .setParameter("periodId", existingReading.getPeriodId())
                    .setParameter("apartmentId", existingReading.getApartmentId())
                    .getSingleResult();
            if (chargeCount != null && chargeCount.longValue() > 0) {
                throw new ConflictException("Meter reading already has generated charges and cannot be modified.");
            }
        }
    }

    private void validateValues(BigDecimal previousValue, BigDecimal currentValue) {
        if (previousValue == null || currentValue == null) {
            throw new IllegalArgumentException("Previous value and current value are required.");
        }
        if (previousValue.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Previous value must be at least 0.");
        }
        if (currentValue.compareTo(previousValue) < 0) {
            throw new IllegalArgumentException("Current value must not be less than previous value.");
        }
    }

    private Long currentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof AppUser user && user.getId() != null) {
            return user.getId();
        }
        throw new IllegalArgumentException("Authenticated user not found in security context.");
    }
}