package vn.bluemoon.api.billing.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class PaymentAllocationId implements Serializable {
    @Column(name = "payment_id")
    private Long paymentId;

    @Column(name = "charge_id")
    private Long chargeId;

    public PaymentAllocationId() {}
    public PaymentAllocationId(Long paymentId, Long chargeId) {
        this.paymentId = paymentId;
        this.chargeId = chargeId;
    }

    public Long getPaymentId() { return paymentId; }
    public Long getChargeId() { return chargeId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PaymentAllocationId that)) return false;
        return Objects.equals(paymentId, that.paymentId) && Objects.equals(chargeId, that.chargeId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(paymentId, chargeId);
    }
}