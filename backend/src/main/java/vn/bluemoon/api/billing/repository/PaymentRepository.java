package vn.bluemoon.api.billing.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.bluemoon.api.billing.domain.Payment;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByHouseholdIdOrderByReceivedAtDesc(Long householdId);
}