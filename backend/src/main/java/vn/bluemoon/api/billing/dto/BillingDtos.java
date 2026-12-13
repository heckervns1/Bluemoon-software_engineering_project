package vn.bluemoon.api.billing.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public final class BillingDtos {

    public record CreateFeeRateRequest(
            @NotBlank String feeTypeCode,
            String vehicleType,
            @NotBlank String unit,
            @Min(0) long amountVnd,
            @NotNull LocalDate effectiveFrom,
            LocalDate effectiveTo
    ) {}

    public record FeeRateResponse(
            Long id,
            String feeTypeCode,
            String vehicleType,
            String unit,
            long amountVnd,
            LocalDate effectiveFrom,
            LocalDate effectiveTo,
            String status
    ) {}

    public record CreateBillingPeriodRequest(
            @NotBlank String name,
            @NotBlank String feeTypeCode,
            @NotNull LocalDate startsOn,
            @NotNull LocalDate endsOn
    ) {}

    public record BillingPeriodResponse(
            Long id,
            String name,
            String feeTypeCode,
            String feeTypeName,
            LocalDate startsOn,
            LocalDate endsOn,
            String status
    ) {}

    public record GenerateChargesRequest(
            LocalDate runDate,
            Map<Long, Long> voluntaryAmountsByHousehold
    ) {}

    public record ChargeItemResponse(
            Long id,
            Long householdId,
            String feeTypeCode,
            Long periodId,
            BigDecimal quantity,
            long unitRateSnapshotVnd,
            long amountDueVnd,
            long allocatedAmountVnd,
            long remainingBalanceVnd,
            String status
    ) {}

    public record GenerateChargesResponse(
            Long periodId,
            int createdCount,
            long totalAmountDueVnd,
            List<ChargeItemResponse> charges,
            List<String> skippedWarnings
    ) {}

    public record RecordPaymentRequest(
            @NotNull Long chargeId,
            @Min(1) long receivedAmountVnd,
            @NotBlank String method,
            String reference
    ) {}

    public record PaymentResponse(
            Long id,
            Long householdId,
            Long chargeId,
            long receivedAmountVnd,
            String method,
            String reference,
            Instant receivedAt,
            Long recordedBy,
            String qrChannelInfo
    ) {}

    public record PeriodSummaryResponse(
            Long periodId,
            String periodName,
            String feeTypeCode,
            long totalChargesCount,
            long paidHouseholdsCount,
            long totalAmountDueVnd,
            long totalCollectedVnd,
            long totalRemainingVnd
    ) {}
}