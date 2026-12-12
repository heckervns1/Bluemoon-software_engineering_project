package vn.bluemoon.api.meter;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MeterReadingRepository extends JpaRepository<MeterReading, Long> {

    List<MeterReading> findAllByOrderByIdDesc();

    List<MeterReading> findByPeriodIdOrderByApartmentIdAscFeeTypeIdAsc(Long periodId);

    List<MeterReading> findByApartmentIdOrderByPeriodIdDescFeeTypeIdAsc(Long apartmentId);

    Optional<MeterReading> findByApartmentIdAndFeeTypeIdAndPeriodId(Long apartmentId, Long feeTypeId, Long periodId);

    boolean existsByApartmentIdAndFeeTypeIdAndPeriodId(Long apartmentId, Long feeTypeId, Long periodId);

    boolean existsByApartmentIdAndFeeTypeIdAndPeriodIdAndIdNot(
            Long apartmentId,
            Long feeTypeId,
            Long periodId,
            Long id
    );
}