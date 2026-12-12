package vn.bluemoon.api.resident.owner;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;

public record ApartmentOwnerRequest(
        @NotNull(message = "Apartment id is required.")
        Long apartmentId,

        @NotNull(message = "Person id is required.")
        Long personId,

        @NotNull(message = "Active from date is required.")
        LocalDate activeFrom,

        LocalDate activeTo
) {
}