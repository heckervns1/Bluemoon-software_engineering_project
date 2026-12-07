package vn.bluemoon.api.meter;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
        name = "meter_readings",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_meter_readings_apt_fee_period",
                columnNames = { "apartment_id", "fee_type_id", "period_id" }
        )
)
public class MeterReading {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "apartment_id", nullable = false)
    private Long apartmentId;

    @Column(name = "fee_type_id", nullable = false)
    private Long feeTypeId;

    @Column(name = "period_id", nullable = false)
    private Long periodId;

    @Column(name = "previous_value", nullable = false, precision = 12, scale = 3)
    private BigDecimal previousValue;

    @Column(name = "current_value", nullable = false, precision = 12, scale = 3)
    private BigDecimal currentValue;

    @Column(name = "read_at", nullable = false)
    private LocalDate readAt;

    @Column(name = "recorded_by", nullable = false)
    private Long recordedBy;

    @PrePersist
    void onCreate() {
        if (this.readAt == null) {
            this.readAt = LocalDate.now();
        }
    }

    public Long getId() {
        return id;
    }

    public Long getApartmentId() {
        return apartmentId;
    }

    public void setApartmentId(Long apartmentId) {
        this.apartmentId = apartmentId;
    }

    public Long getFeeTypeId() {
        return feeTypeId;
    }

    public void setFeeTypeId(Long feeTypeId) {
        this.feeTypeId = feeTypeId;
    }

    public Long getPeriodId() {
        return periodId;
    }

    public void setPeriodId(Long periodId) {
        this.periodId = periodId;
    }

    public BigDecimal getPreviousValue() {
        return previousValue;
    }

    public void setPreviousValue(BigDecimal previousValue) {
        this.previousValue = previousValue;
    }

    public BigDecimal getCurrentValue() {
        return currentValue;
    }

    public void setCurrentValue(BigDecimal currentValue) {
        this.currentValue = currentValue;
    }

    public LocalDate getReadAt() {
        return readAt;
    }

    public void setReadAt(LocalDate readAt) {
        this.readAt = readAt;
    }

    public Long getRecordedBy() {
        return recordedBy;
    }

    public void setRecordedBy(Long recordedBy) {
        this.recordedBy = recordedBy;
    }
}