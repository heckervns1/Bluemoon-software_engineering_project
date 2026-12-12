package vn.bluemoon.api.apartment;

import java.math.BigDecimal;
import java.time.Instant;

public record ApartmentResponse(
        Long id,
        String code,
        String building,
        Integer floor,
        BigDecimal areaM2,
        String status,
        Instant createdAt
) {
    public static ApartmentResponse from(Apartment apartment) {
        return new ApartmentResponse(
                apartment.getId(),
                apartment.getCode(),
                apartment.getBuilding(),
                apartment.getFloor(),
                apartment.getAreaM2(),
                apartment.getStatus(),
                apartment.getCreatedAt()
        );
    }
}