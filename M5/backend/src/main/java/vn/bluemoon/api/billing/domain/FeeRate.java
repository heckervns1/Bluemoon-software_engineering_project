package vn.bluemoon.api.billing.domain;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "fee_rates")
public class FeeRate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "fee_type_id", nullable = false)
    private FeeType feeType;

    @Column(name = "vehicle_type", length = 20)
    private String vehicleType;

    @Column(nullable = false, length = 30)
    private String unit;

    @Column(name = "amount_vnd", nullable = false)
    private long amountVnd;

    @Column(name = "effective_from", nullable = false)
    private LocalDate effectiveFrom;

    @Column(name = "effective_to")
    private LocalDate effectiveTo;

    @Column(nullable = false, length = 20)
    private String status = "ACTIVE";

    public FeeRate() {}

    public FeeRate(FeeType feeType, String vehicleType, String unit, long amountVnd, LocalDate effectiveFrom, LocalDate effectiveTo) {
        this.feeType = feeType;
        this.vehicleType = vehicleType;
        this.unit = unit;
        this.amountVnd = amountVnd;
        this.effectiveFrom = effectiveFrom;
        this.effectiveTo = effectiveTo;
    }

    public Long getId() { return id; }
    public FeeType getFeeType() { return feeType; }
    public String getVehicleType() { return vehicleType; }
    public String getUnit() { return unit; }
    public long getAmountVnd() { return amountVnd; }
    public LocalDate getEffectiveFrom() { return effectiveFrom; }
    public LocalDate getEffectiveTo() { return effectiveTo; }
    public String getStatus() { return status; }
    public void setEffectiveTo(LocalDate effectiveTo) { this.effectiveTo = effectiveTo; }
    public void setStatus(String status) { this.status = status; }
}