package vn.bluemoon.api.meter;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record MeterReadingRequest(
        @NotNull(message = "Apartment id is required.")
        Long apartmentId,

        @NotNull(message = "Fee type id is required.")
        Long feeTypeId,

        @NotNull(message = "Billing period id is required.")
        Long periodId,

        @NotNull(message = "Previous value is required.")
        @DecimalMin(value = "0.000", message = "Previous value must be at least 0.")
        BigDecimal previousValue,

        @NotNull(message = "Current value is required.")
        @DecimalMin(value = "0.000", message = "Current value must be at least 0.")
        BigDecimal currentValue,

        LocalDate readAt
) {
}