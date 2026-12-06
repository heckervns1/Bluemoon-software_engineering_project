package vn.bluemoon.api.resident.household;

import java.time.Instant;
import java.time.LocalDate;

public record HouseholdResponse(
        Long id,
        Long apartmentId,
        String householdCode,
        LocalDate activeFrom,
        LocalDate activeTo,
        String status,
        Instant createdAt
) {
    public static HouseholdResponse from(Household household) {
        return new HouseholdResponse(
                household.getId(),
                household.getApartmentId(),
                household.getHouseholdCode(),
                household.getActiveFrom(),
                household.getActiveTo(),
                household.getStatus(),
                household.getCreatedAt()
        );
    }
}