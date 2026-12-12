package vn.bluemoon.api.resident.household;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface HouseholdResidentRepository extends JpaRepository<HouseholdResident, HouseholdResidentId> {

    boolean existsByHouseholdIdAndPersonIdAndActiveFrom(Long householdId, Long personId, LocalDate activeFrom);

    List<HouseholdResident> findByHouseholdIdOrderByActiveFromDesc(Long householdId);
}