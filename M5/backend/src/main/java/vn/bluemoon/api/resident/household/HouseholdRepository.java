package vn.bluemoon.api.resident.household;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface HouseholdRepository extends JpaRepository<Household, Long> {

    List<Household> findByApartmentIdOrderByActiveFromDesc(Long apartmentId);

    List<Household> findAllByOrderByIdDesc();

    boolean existsByApartmentIdAndStatus(Long apartmentId, String status);

    boolean existsByApartmentIdAndStatusAndIdNot(Long apartmentId, String status, Long id);
}