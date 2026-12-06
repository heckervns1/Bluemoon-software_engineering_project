package vn.bluemoon.api.resident.household;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record HouseholdRequest(
        @NotNull(message = "Apartment id is required.")
        Long apartmentId,

        @NotBlank(message = "Household code is required.")
        @Size(max = 50, message = "Household code must be at most 50 characters.")
        String householdCode,

        @NotNull(message = "Active from date is required.")
        LocalDate activeFrom,

        LocalDate activeTo,

        @Pattern(regexp = "ACTIVE|INACTIVE", message = "Household status must be ACTIVE or INACTIVE.")
        String status
) {
}