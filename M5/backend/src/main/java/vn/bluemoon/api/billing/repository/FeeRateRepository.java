package vn.bluemoon.api.billing.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import vn.bluemoon.api.billing.domain.FeeRate;
import java.time.LocalDate;
import java.util.List;

public interface FeeRateRepository extends JpaRepository<FeeRate, Long> {
    @Query("""
        SELECT r FROM FeeRate r
        WHERE r.feeType.id = :feeTypeId
          AND r.status = 'ACTIVE'
          AND r.effectiveFrom <= :onDate
          AND (r.effectiveTo IS NULL OR r.effectiveTo >= :onDate)
        ORDER BY r.effectiveFrom DESC, r.id DESC
    """)
    List<FeeRate> findActiveRates(Long feeTypeId, LocalDate onDate);

    // Mọi đơn giá còn ACTIVE của một loại phí, bất kể ngày hiệu lực (dùng khi thay thế bằng đơn giá mới)
    @Query("""
        SELECT r FROM FeeRate r
        WHERE r.feeType.id = :feeTypeId
          AND r.status = 'ACTIVE'
    """)
    List<FeeRate> findAllActiveByFeeType(Long feeTypeId);
}