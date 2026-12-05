package vn.bluemoon.api.billing.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.bluemoon.api.billing.domain.FeeType;
import java.util.Optional;

public interface FeeTypeRepository extends JpaRepository<FeeType, Long> {
    Optional<FeeType> findByCode(String code);
}