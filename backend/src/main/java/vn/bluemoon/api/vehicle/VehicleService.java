package vn.bluemoon.api.vehicle;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.bluemoon.api.resident.household.HouseholdRepository;

@Service
@Transactional(readOnly = true)
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final HouseholdRepository householdRepository;

    public VehicleService(VehicleRepository vehicleRepository, HouseholdRepository householdRepository) {
        this.vehicleRepository = vehicleRepository;
        this.householdRepository = householdRepository;
    }

    public List<VehicleResponse> findAll(Long householdId, String plateQuery) {
        List<Vehicle> list;
        if (householdId != null) {
            list = vehicleRepository.findByHouseholdIdOrderByIdDesc(householdId);
        } else if (plateQuery != null && !plateQuery.isBlank()) {
            list = vehicleRepository.findByPlateNumberContainingOrderByIdDesc(normalizePlate(plateQuery));
        } else {
            list = vehicleRepository.findAllByOrderByIdDesc();
        }
        return list.stream().map(VehicleResponse::from).toList();
    }

    public VehicleResponse findById(Long id) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Vehicle not found: " + id));
        return VehicleResponse.from(vehicle);
    }

    @Transactional
    public VehicleResponse create(VehicleRequest request) {
        if (!householdRepository.existsById(request.householdId())) {
            throw new IllegalArgumentException("Household not found: " + request.householdId());
        }

        String normalizedPlate = normalizePlate(request.plateNumber());
        String targetStatus = request.status() != null ? request.status() : "ACTIVE";
        if ("ACTIVE".equals(targetStatus)
                && vehicleRepository.existsByPlateNumberAndStatus(normalizedPlate, "ACTIVE")) {
            throw new IllegalArgumentException("Active vehicle with plate number already exists: " + normalizedPlate);
        }

        Vehicle vehicle = new Vehicle();
        vehicle.setHouseholdId(request.householdId());
        vehicle.setVehicleType(request.vehicleType().trim().toUpperCase());
        vehicle.setPlateNumber(normalizedPlate);
        vehicle.setStatus(targetStatus);
        return VehicleResponse.from(vehicleRepository.save(vehicle));
    }

    @Transactional
    public VehicleResponse update(Long id, VehicleRequest request) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Vehicle not found: " + id));
        if (!householdRepository.existsById(request.householdId())) {
            throw new IllegalArgumentException("Household not found: " + request.householdId());
        }

        String normalizedPlate = normalizePlate(request.plateNumber());
        String targetStatus = request.status() != null ? request.status() : vehicle.getStatus();
        if ("ACTIVE".equals(targetStatus)
                && vehicleRepository.existsByPlateNumberAndStatusAndIdNot(normalizedPlate, "ACTIVE", id)) {
            throw new IllegalArgumentException("Active vehicle with plate number already exists: " + normalizedPlate);
        }

        vehicle.setHouseholdId(request.householdId());
        vehicle.setVehicleType(request.vehicleType().trim().toUpperCase());
        vehicle.setPlateNumber(normalizedPlate);
        vehicle.setStatus(targetStatus);
        return VehicleResponse.from(vehicleRepository.save(vehicle));
    }

    @Transactional
    public VehicleResponse deactivate(Long id) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Vehicle not found: " + id));
        vehicle.setStatus("INACTIVE");
        return VehicleResponse.from(vehicleRepository.save(vehicle));
    }

    private String normalizePlate(String rawPlate) {
        if (rawPlate == null) {
            return null;
        }
        String normalized = rawPlate.toUpperCase().replaceAll("[^A-Z0-9]", "");
        if (normalized.isBlank()) {
            throw new IllegalArgumentException("Plate number must contain alphanumeric characters.");
        }
        return normalized;
    }
}