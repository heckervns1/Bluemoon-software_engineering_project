package vn.bluemoon.api.vehicle;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    List<Vehicle> findAllByOrderByIdDesc();

    List<Vehicle> findByHouseholdIdOrderByIdDesc(Long householdId);

    List<Vehicle> findByPlateNumberContainingOrderByIdDesc(String plateNumber);

    boolean existsByPlateNumberAndStatus(String plateNumber, String status);

    boolean existsByPlateNumberAndStatusAndIdNot(String plateNumber, String status, Long id);
}