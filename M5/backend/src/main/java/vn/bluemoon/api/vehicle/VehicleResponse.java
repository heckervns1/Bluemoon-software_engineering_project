package vn.bluemoon.api.vehicle;

import java.time.Instant;

public record VehicleResponse(
        Long id,
        Long householdId,
        String vehicleType,
        String plateNumber,
        String status,
        Instant createdAt
) {
    public static VehicleResponse from(Vehicle vehicle) {
        return new VehicleResponse(
                vehicle.getId(),
                vehicle.getHouseholdId(),
                vehicle.getVehicleType(),
                vehicle.getPlateNumber(),
                vehicle.getStatus(),
                vehicle.getCreatedAt()
        );
    }
}