package vn.bluemoon.api.billing.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "payments")
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "household_id", nullable = false)
    private Long householdId;

    @Column(name = "received_amount_vnd", nullable = false)
    private long receivedAmountVnd;

    @Column(name = "received_at", nullable = false)
    private Instant receivedAt = Instant.now();

    @Column(nullable = false, length = 30)
    private String method;

    @Column(length = 100)
    private String reference;

    @Column(name = "recorded_by", nullable = false)
    private Long recordedBy;

    public Payment() {}

    public Payment(Long householdId, long receivedAmountVnd, String method, String reference, Long recordedBy) {
        this.householdId = householdId;
        this.receivedAmountVnd = receivedAmountVnd;
        this.method = method;
        this.reference = reference;
        this.recordedBy = recordedBy;
    }

    public Long getId() { return id; }
    public Long getHouseholdId() { return householdId; }
    public long getReceivedAmountVnd() { return receivedAmountVnd; }
    public Instant getReceivedAt() { return receivedAt; }
    public String getMethod() { return method; }
    public String getReference() { return reference; }
    public Long getRecordedBy() { return recordedBy; }
}