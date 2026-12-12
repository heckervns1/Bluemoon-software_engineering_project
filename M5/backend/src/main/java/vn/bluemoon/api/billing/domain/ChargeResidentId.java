package vn.bluemoon.api.billing.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class ChargeResidentId implements Serializable {
    @Column(name = "person_id")
    private Long personId;

    @Column(name = "fee_type_id")
    private Long feeTypeId;

    @Column(name = "billing_year")
    private int billingYear;

    public ChargeResidentId() {}
    public ChargeResidentId(Long personId, Long feeTypeId, int billingYear) {
        this.personId = personId;
        this.feeTypeId = feeTypeId;
        this.billingYear = billingYear;
    }

    public Long getPersonId() { return personId; }
    public Long getFeeTypeId() { return feeTypeId; }
    public int getBillingYear() { return billingYear; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ChargeResidentId that)) return false;
        return billingYear == that.billingYear && Objects.equals(personId, that.personId) && Objects.equals(feeTypeId, that.feeTypeId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(personId, feeTypeId, billingYear);
    }
}