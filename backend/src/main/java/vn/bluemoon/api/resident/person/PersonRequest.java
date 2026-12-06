package vn.bluemoon.api.resident.person;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PersonRequest(
        @NotBlank(message = "Display name is required.")
        @Size(max = 150, message = "Display name must be at most 150 characters.")
        String displayName,

        @Pattern(regexp = "ACTIVE|INACTIVE", message = "Person status must be ACTIVE or INACTIVE.")
        String status
) {
}