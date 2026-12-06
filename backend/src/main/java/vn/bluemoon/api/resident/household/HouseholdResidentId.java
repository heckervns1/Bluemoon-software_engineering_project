package vn.bluemoon.api.resident.household;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

public class HouseholdResidentId implements Serializable {

    private Long householdId;
    private Long personId;
    private LocalDate activeFrom;

    public HouseholdResidentId() {
    }

    public HouseholdResidentId(Long householdId, Long personId, LocalDate activeFrom) {
        this.householdId = householdId;
        this.personId = personId;
        this.activeFrom = activeFrom;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof HouseholdResidentId that)) {
            return false;
        }
        return Objects.equals(householdId, that.householdId)
                && Objects.equals(personId, that.personId)
                && Objects.equals(activeFrom, that.activeFrom);
    }

    @Override
    public int hashCode() {
        return Objects.hash(householdId, personId, activeFrom);
    }
}