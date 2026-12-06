package vn.bluemoon.api.resident.household;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record HouseholdResidentRequest(
        @NotNull(message = "Household id is required.")
        Long householdId,

        @NotNull(message = "Person id is required.")
        Long personId,

        @Size(max = 50, message = "Relationship must be at most 50 characters.")
        String relationship,

        @NotNull(message = "Active from date is required.")
        LocalDate activeFrom,

        LocalDate activeTo
) {
}