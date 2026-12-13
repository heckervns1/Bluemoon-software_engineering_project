package vn.bluemoon.api.billing.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "charge_residents")
public class ChargeResident {
    @EmbeddedId
    private ChargeResidentId id;

    @Column(name = "charge_id", nullable = false)
    private Long chargeId;

    @Column(name = "amount_due_vnd", nullable = false)
    private long amountDueVnd;

    public ChargeResident() {}
    public ChargeResident(ChargeResidentId id, Long chargeId, long amountDueVnd) {
        this.id = id;
        this.chargeId = chargeId;
        this.amountDueVnd = amountDueVnd;
    }

    public ChargeResidentId getId() { return id; }
    public Long getChargeId() { return chargeId; }
    public long getAmountDueVnd() { return amountDueVnd; }
}