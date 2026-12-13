package vn.bluemoon.api.billing.domain;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "billing_periods")
public class BillingPeriod {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "fee_type_id", nullable = false)
    private FeeType feeType;

    @Column(name = "starts_on", nullable = false)
    private LocalDate startsOn;

    @Column(name = "ends_on", nullable = false)
    private LocalDate endsOn;

    @Column(nullable = false, length = 20)
    private String status = "OPEN";

    @Column(name = "created_by", nullable = false)
    private Long createdBy;

    public BillingPeriod() {}

    public BillingPeriod(String name, FeeType feeType, LocalDate startsOn, LocalDate endsOn, Long createdBy) {
        this.name = name;
        this.feeType = feeType;
        this.startsOn = startsOn;
        this.endsOn = endsOn;
        this.createdBy = createdBy;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public FeeType getFeeType() { return feeType; }
    public LocalDate getStartsOn() { return startsOn; }
    public LocalDate getEndsOn() { return endsOn; }
    public String getStatus() { return status; }
    public Long getCreatedBy() { return createdBy; }
    public void setStatus(String status) { this.status = status; }
}