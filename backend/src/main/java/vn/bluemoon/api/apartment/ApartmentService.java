package vn.bluemoon.api.apartment;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ApartmentService {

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
                .orElseThrow(() -> new IllegalArgumentException("Apartment not found: " + id));
        return ApartmentResponse.from(apartment);
    }

    @Transactional
    public ApartmentResponse create(ApartmentRequest request) {
        String normalizedCode = normalizeCode(request.code());
        if (apartmentRepository.existsByCodeIgnoreCase(normalizedCode)) {
            throw new IllegalArgumentException("Apartment code already exists: " + normalizedCode);
        }

        Apartment apartment = new Apartment();
        apartment.setCode(normalizedCode);
        apartment.setBuilding(trimToNull(request.building()));
        apartment.setFloor(request.floor());
        apartment.setAreaM2(request.areaM2());
        apartment.setStatus(request.status() != null ? request.status() : "ACTIVE");

        return ApartmentResponse.from(apartmentRepository.save(apartment));
    }

    @Transactional
    public ApartmentResponse update(Long id, ApartmentRequest request) {
        Apartment apartment = apartmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Apartment not found: " + id));

        String normalizedCode = normalizeCode(request.code());
        if (apartmentRepository.existsByCodeIgnoreCaseAndIdNot(normalizedCode, id)) {
            throw new IllegalArgumentException("Apartment code already exists: " + normalizedCode);
        }

        apartment.setCode(normalizedCode);
        apartment.setBuilding(trimToNull(request.building()));
        apartment.setFloor(request.floor());
        apartment.setAreaM2(request.areaM2());
        if (request.status() != null) {
            apartment.setStatus(request.status());
        }

        return ApartmentResponse.from(apartmentRepository.save(apartment));
    }

    @Transactional
    public ApartmentResponse deactivate(Long id) {
        Apartment apartment = apartmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Apartment not found: " + id));
        apartment.setStatus("INACTIVE");
        return ApartmentResponse.from(apartmentRepository.save(apartment));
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