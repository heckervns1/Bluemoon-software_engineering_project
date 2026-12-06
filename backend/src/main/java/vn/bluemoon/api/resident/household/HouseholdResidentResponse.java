package vn.bluemoon.api.resident.household;

import java.time.LocalDate;

public record HouseholdResidentResponse(
        Long householdId,
        Long personId,
        String relationship,
        LocalDate activeFrom,
        LocalDate activeTo
) {
    public static HouseholdResidentResponse from(HouseholdResident resident) {
        return new HouseholdResidentResponse(
                resident.getHouseholdId(),
                resident.getPersonId(),
                resident.getRelationship(),
                resident.getActiveFrom(),
                resident.getActiveTo()
        );
    }
}