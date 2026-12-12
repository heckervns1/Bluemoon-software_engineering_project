package vn.bluemoon.api.billing.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "payment_allocations")
public class PaymentAllocation {
    @EmbeddedId
    private PaymentAllocationId id;

    @Column(name = "allocated_amount_vnd", nullable = false)
    private long allocatedAmountVnd;

    public PaymentAllocation() {}
    public PaymentAllocation(PaymentAllocationId id, long allocatedAmountVnd) {
        this.id = id;
        this.allocatedAmountVnd = allocatedAmountVnd;
    }

    public PaymentAllocationId getId() { return id; }
    public long getAllocatedAmountVnd() { return allocatedAmountVnd; }
}