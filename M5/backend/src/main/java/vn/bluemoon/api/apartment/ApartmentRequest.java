package vn.bluemoon.api.apartment;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ApartmentRequest(
        @NotBlank(message = "Apartment code is required.")
        @Size(max = 50, message = "Apartment code must be at most 50 characters.")
        String code,

        @Size(max = 100, message = "Building must be at most 100 characters.")
        String building,

        Integer floor,

        @NotNull(message = "Area is required.")
        @DecimalMin(value = "0.01", message = "Area must be greater than 0.")
        BigDecimal areaM2,

        @Pattern(regexp = "ACTIVE|INACTIVE", message = "Apartment status must be ACTIVE or INACTIVE.")
        String status
) {
}