package vn.bluemoon.api.billing.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "charges", uniqueConstraints = {
    @UniqueConstraint(name = "uk_charges_household_type_period", columnNames = {"household_id", "fee_type_id", "period_id"})
})
public class Charge {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "household_id", nullable = false)
    private Long householdId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "fee_type_id", nullable = false)
    private FeeType feeType;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "period_id", nullable = false)
    private BillingPeriod period;

    @Column(name = "fee_rate_id")
    private Long feeRateId;

    @Column(name = "meter_reading_id")
    private Long meterReadingId;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal quantity;

    @Column(name = "unit_rate_snapshot_vnd", nullable = false)
    private long unitRateSnapshotVnd;

    @Column(name = "amount_due_vnd", nullable = false)
    private long amountDueVnd;

    @Column(nullable = false, length = 20)
    private String status = "UNPAID";

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "created_by", nullable = false)
    private Long createdBy;

    public Charge() {}

    public Charge(Long householdId, FeeType feeType, BillingPeriod period, Long feeRateId, Long meterReadingId,
                  BigDecimal quantity, long unitRateSnapshotVnd, long amountDueVnd, Long createdBy) {
        this.householdId = householdId;
        this.feeType = feeType;
        this.period = period;
        this.feeRateId = feeRateId;
        this.meterReadingId = meterReadingId;
        this.quantity = quantity;
        this.unitRateSnapshotVnd = unitRateSnapshotVnd;
        this.amountDueVnd = amountDueVnd;
        this.createdBy = createdBy;
    }

    public Long getId() { return id; }
    public Long getHouseholdId() { return householdId; }
    public FeeType getFeeType() { return feeType; }
    public BillingPeriod getPeriod() { return period; }
    public Long getFeeRateId() { return feeRateId; }
    public Long getMeterReadingId() { return meterReadingId; }
    public BigDecimal getQuantity() { return quantity; }
    public long getUnitRateSnapshotVnd() { return unitRateSnapshotVnd; }
    public long getAmountDueVnd() { return amountDueVnd; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Long getCreatedBy() { return createdBy; }
    public void setStatus(String status) { this.status = status; }
}