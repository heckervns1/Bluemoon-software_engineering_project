package vn.bluemoon.api.vehicle;

import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.bluemoon.api.common.ConflictException;
import vn.bluemoon.api.common.ResourceNotFoundException;
import vn.bluemoon.api.resident.household.HouseholdRepository;

@Service
@Transactional(readOnly = true)
public class VehicleService {

    private static final Set<String> ALLOWED_VEHICLE_TYPES = Set.of("MOTORBIKE", "CAR");
    private static final Set<String> ALLOWED_STATUSES = Set.of("ACTIVE", "INACTIVE");

    private final VehicleRepository vehicleRepository;
    private final HouseholdRepository householdRepository;

    public VehicleService(VehicleRepository vehicleRepository, HouseholdRepository householdRepository) {
        this.vehicleRepository = vehicleRepository;
        this.householdRepository = householdRepository;
    }

    public List<VehicleResponse> findAll(Long householdId, String plateQuery) {
        boolean hasPlate = plateQuery != null && !plateQuery.isBlank();
        String normalizedPlate = hasPlate ? normalizePlate(plateQuery) : null;

        List<Vehicle> list;
        if (householdId != null && hasPlate) {
            list = vehicleRepository.findByHouseholdIdOrderByIdDesc(householdId)
                    .stream()
                    .filter(v -> v.getPlateNumber() != null && v.getPlateNumber().contains(normalizedPlate))
                    .toList();
        } else if (householdId != null) {
            list = vehicleRepository.findByHouseholdIdOrderByIdDesc(householdId);
        } else if (hasPlate) {
            list = vehicleRepository.findByPlateNumberContainingOrderByIdDesc(normalizedPlate);
        } else {
            list = vehicleRepository.findAllByOrderByIdDesc();
        }
        return list.stream().map(VehicleResponse::from).toList();
    }

    public VehicleResponse findById(Long id) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found: " + id));
        return VehicleResponse.from(vehicle);
    }

    @Transactional
    public VehicleResponse create(VehicleRequest request) {
        if (!householdRepository.existsById(request.householdId())) {
            throw new ResourceNotFoundException("Household not found: " + request.householdId());
        }

        String normalizedType = normalizeVehicleType(request.vehicleType());
        String normalizedPlate = normalizePlate(request.plateNumber());
        String targetStatus = normalizeStatus(request.status() != null ? request.status() : "ACTIVE");
        if ("ACTIVE".equals(targetStatus)
                && vehicleRepository.existsByPlateNumberAndStatus(normalizedPlate, "ACTIVE")) {
            throw new ConflictException("Active vehicle with plate number already exists: " + normalizedPlate);
        }

        Vehicle vehicle = new Vehicle();
        vehicle.setHouseholdId(request.householdId());
        vehicle.setVehicleType(normalizedType);
        vehicle.setPlateNumber(normalizedPlate);
        vehicle.setStatus(targetStatus);
        return VehicleResponse.from(vehicleRepository.save(vehicle));
    }

    @Transactional
    public VehicleResponse update(Long id, VehicleRequest request) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found: " + id));
        if (!householdRepository.existsById(request.householdId())) {
            throw new ResourceNotFoundException("Household not found: " + request.householdId());
        }

        String normalizedType = normalizeVehicleType(request.vehicleType());
        String normalizedPlate = normalizePlate(request.plateNumber());
        String targetStatus = normalizeStatus(request.status() != null ? request.status() : vehicle.getStatus());
        if ("ACTIVE".equals(targetStatus)
                && vehicleRepository.existsByPlateNumberAndStatusAndIdNot(normalizedPlate, "ACTIVE", id)) {
            throw new ConflictException("Active vehicle with plate number already exists: " + normalizedPlate);
        }

        vehicle.setHouseholdId(request.householdId());
        vehicle.setVehicleType(normalizedType);
        vehicle.setPlateNumber(normalizedPlate);
        vehicle.setStatus(targetStatus);
        return VehicleResponse.from(vehicleRepository.save(vehicle));
    }

    @Transactional
    public VehicleResponse deactivate(Long id) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found: " + id));
        vehicle.setStatus("INACTIVE");
        return VehicleResponse.from(vehicleRepository.save(vehicle));
    }

    private String normalizeVehicleType(String rawType) {
        if (rawType == null || rawType.isBlank()) {
            throw new IllegalArgumentException("Vehicle type is required.");
        }
        String normalized = rawType.trim().toUpperCase();
        if (!ALLOWED_VEHICLE_TYPES.contains(normalized)) {
            throw new IllegalArgumentException("Unsupported vehicle type: " + rawType + ". Expected MOTORBIKE or CAR.");
        }
        return normalized;
    }

    private String normalizeStatus(String rawStatus) {
        if (rawStatus == null || rawStatus.isBlank()) {
            throw new IllegalArgumentException("Vehicle status is required.");
        }
        String normalized = rawStatus.trim().toUpperCase();
        if (!ALLOWED_STATUSES.contains(normalized)) {
            throw new IllegalArgumentException("Unsupported vehicle status: " + rawStatus + ". Expected ACTIVE or INACTIVE.");
        }
        return normalized;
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