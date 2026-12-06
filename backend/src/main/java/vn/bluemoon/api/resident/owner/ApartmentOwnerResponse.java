package vn.bluemoon.api.resident.owner;

import java.time.LocalDate;

public record ApartmentOwnerResponse(
        Long apartmentId,
        Long personId,
        LocalDate activeFrom,
        LocalDate activeTo
) {
    public static ApartmentOwnerResponse from(ApartmentOwner owner) {
        return new ApartmentOwnerResponse(
                owner.getApartmentId(),
                owner.getPersonId(),
                owner.getActiveFrom(),
                owner.getActiveTo()
        );
    }
}