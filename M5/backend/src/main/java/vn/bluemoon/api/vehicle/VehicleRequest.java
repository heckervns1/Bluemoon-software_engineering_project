package vn.bluemoon.api.vehicle;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record VehicleRequest(
        @NotNull(message = "Household id is required.")
        Long householdId,

        @NotBlank(message = "Vehicle type is required.")
        @Size(max = 50, message = "Vehicle type must be at most 50 characters.")
        String vehicleType,

        @NotBlank(message = "Plate number is required.")
        @Size(max = 30, message = "Plate number must be at most 30 characters.")
        String plateNumber,

        @Pattern(regexp = "ACTIVE|INACTIVE", message = "Vehicle status must be ACTIVE or INACTIVE.")
        String status
) {
}