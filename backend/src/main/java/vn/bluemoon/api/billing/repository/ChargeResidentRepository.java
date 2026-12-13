package vn.bluemoon.api.billing.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.bluemoon.api.billing.domain.ChargeResident;
import vn.bluemoon.api.billing.domain.ChargeResidentId;

public interface ChargeResidentRepository extends JpaRepository<ChargeResident, ChargeResidentId> {
    boolean existsByIdPersonIdAndIdFeeTypeIdAndIdBillingYear(Long personId, Long feeTypeId, int billingYear);
}