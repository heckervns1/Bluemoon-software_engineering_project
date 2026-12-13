package vn.bluemoon.api.billing.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.bluemoon.api.billing.domain.BillingPeriod;

public interface BillingPeriodRepository extends JpaRepository<BillingPeriod, Long> {
    boolean existsByNameAndFeeTypeId(String name, Long feeTypeId);
}