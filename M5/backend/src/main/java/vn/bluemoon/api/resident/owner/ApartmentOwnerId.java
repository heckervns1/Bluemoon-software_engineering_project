package vn.bluemoon.api.resident.owner;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

public class ApartmentOwnerId implements Serializable {

    private Long apartmentId;
    private Long personId;
    private LocalDate activeFrom;

    public ApartmentOwnerId() {
    }

    public ApartmentOwnerId(Long apartmentId, Long personId, LocalDate activeFrom) {
        this.apartmentId = apartmentId;
        this.personId = personId;
        this.activeFrom = activeFrom;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ApartmentOwnerId that)) {
            return false;
        }
        return Objects.equals(apartmentId, that.apartmentId)
                && Objects.equals(personId, that.personId)
                && Objects.equals(activeFrom, that.activeFrom);
    }

    @Override
    public int hashCode() {
        return Objects.hash(apartmentId, personId, activeFrom);
    }
}