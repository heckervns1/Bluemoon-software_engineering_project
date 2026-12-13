package vn.bluemoon.api.billing.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import vn.bluemoon.api.billing.domain.Charge;
import java.util.List;

public interface ChargeRepository extends JpaRepository<Charge, Long> {
    boolean existsByHouseholdIdAndFeeTypeIdAndPeriodId(Long householdId, Long feeTypeId, Long periodId);
    List<Charge> findByPeriodId(Long periodId);
    List<Charge> findByHouseholdId(Long householdId);
    List<Charge> findByPeriodIdAndHouseholdId(Long periodId, Long householdId);

    @Query("SELECT COALESCE(SUM(pa.allocatedAmountVnd), 0) FROM PaymentAllocation pa WHERE pa.id.chargeId = :chargeId")
    long sumAllocatedByChargeId(Long chargeId);
}