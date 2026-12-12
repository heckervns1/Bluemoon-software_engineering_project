package vn.bluemoon.api.resident.person;

import java.time.Instant;

public record PersonResponse(
        Long id,
        String displayName,
        String status,
        Instant createdAt
) {
    public static PersonResponse from(Person person) {
        return new PersonResponse(
                person.getId(),
                person.getDisplayName(),
                person.getStatus(),
                person.getCreatedAt()
        );
    }
}