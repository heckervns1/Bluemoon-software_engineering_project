package vn.bluemoon.api.apartment;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.bluemoon.api.common.ConflictException;
import vn.bluemoon.api.common.ResourceNotFoundException;

@Service
@Transactional(readOnly = true)
public class ApartmentService {

    private static final Set<String> ALLOWED_STATUSES = Set.of("ACTIVE", "INACTIVE");

    private final ApartmentRepository apartmentRepository;

    public ApartmentService(ApartmentRepository apartmentRepository) {
        this.apartmentRepository = apartmentRepository;
    }

    public List<ApartmentResponse> findAll() {
        return apartmentRepository.findAllByOrderByCodeAsc()
                .stream()
                .map(ApartmentResponse::from)
                .toList();
    }

    public ApartmentResponse findById(Long id) {
        Apartment apartment = apartmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Apartment not found: " + id));
        return ApartmentResponse.from(apartment);
    }

    @Transactional
    public ApartmentResponse create(ApartmentRequest request) {
        String normalizedCode = normalizeCode(request.code());
        validateArea(request.areaM2());
        String status = normalizeStatus(request.status() != null ? request.status() : "ACTIVE");

        if (apartmentRepository.existsByCodeIgnoreCase(normalizedCode)) {
            throw new ConflictException("Apartment code already exists: " + normalizedCode);
        }

        Apartment apartment = new Apartment();
        apartment.setCode(normalizedCode);
        apartment.setBuilding(trimToNull(request.building()));
        apartment.setFloor(request.floor());
        apartment.setAreaM2(request.areaM2());
        apartment.setStatus(status);

        return ApartmentResponse.from(apartmentRepository.save(apartment));
    }

    @Transactional
    public ApartmentResponse update(Long id, ApartmentRequest request) {
        Apartment apartment = apartmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Apartment not found: " + id));

        String normalizedCode = normalizeCode(request.code());
        validateArea(request.areaM2());

        if (apartmentRepository.existsByCodeIgnoreCaseAndIdNot(normalizedCode, id)) {
            throw new ConflictException("Apartment code already exists: " + normalizedCode);
        }

        apartment.setCode(normalizedCode);
        apartment.setBuilding(trimToNull(request.building()));
        apartment.setFloor(request.floor());
        apartment.setAreaM2(request.areaM2());
        if (request.status() != null) {
            apartment.setStatus(normalizeStatus(request.status()));
        }

        return ApartmentResponse.from(apartmentRepository.save(apartment));
    }

    @Transactional
    public ApartmentResponse deactivate(Long id) {
        Apartment apartment = apartmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Apartment not found: " + id));
        apartment.setStatus("INACTIVE");
        return ApartmentResponse.from(apartmentRepository.save(apartment));
    }

    private void validateArea(BigDecimal areaM2) {
        if (areaM2 == null || areaM2.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Apartment areaM2 must be greater than 0.");
        }
    }

    private String normalizeStatus(String rawStatus) {
        String normalized = rawStatus.trim().toUpperCase();
        if (!ALLOWED_STATUSES.contains(normalized)) {
            throw new IllegalArgumentException("Unsupported apartment status: " + rawStatus);
        }
        return normalized;
    }

    private String normalizeCode(String code) {
        return code == null ? null : code.trim().toUpperCase();
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}