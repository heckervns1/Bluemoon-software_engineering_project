package vn.bluemoon.api.billing.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.bluemoon.api.billing.domain.PaymentAllocation;
import vn.bluemoon.api.billing.domain.PaymentAllocationId;

public interface PaymentAllocationRepository extends JpaRepository<PaymentAllocation, PaymentAllocationId> {
}