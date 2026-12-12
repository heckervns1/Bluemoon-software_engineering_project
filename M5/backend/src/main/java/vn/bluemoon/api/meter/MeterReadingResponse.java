package vn.bluemoon.api.meter;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MeterReadingResponse(
        Long id,
        Long apartmentId,
        Long feeTypeId,
        Long periodId,
        BigDecimal previousValue,
        BigDecimal currentValue,
        BigDecimal usage,
        LocalDate readAt,
        Long recordedBy
) {
    public static MeterReadingResponse from(MeterReading reading) {
        BigDecimal usage = reading.getCurrentValue().subtract(reading.getPreviousValue());
        return new MeterReadingResponse(
                reading.getId(),
                reading.getApartmentId(),
                reading.getFeeTypeId(),
                reading.getPeriodId(),
                reading.getPreviousValue(),
                reading.getCurrentValue(),
                usage,
                reading.getReadAt(),
                reading.getRecordedBy()
        );
    }
}