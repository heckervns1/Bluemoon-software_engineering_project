package vn.bluemoon.api.resident.owner;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.bluemoon.api.apartment.ApartmentRepository;
import vn.bluemoon.api.common.ConflictException;
import vn.bluemoon.api.common.ResourceNotFoundException;
import vn.bluemoon.api.resident.person.PersonRepository;

@Service
@Transactional(readOnly = true)
public class ApartmentOwnerService {

    private final ApartmentOwnerRepository apartmentOwnerRepository;
    private final ApartmentRepository apartmentRepository;
    private final PersonRepository personRepository;

    public ApartmentOwnerService(
            ApartmentOwnerRepository apartmentOwnerRepository,
            ApartmentRepository apartmentRepository,
            PersonRepository personRepository) {
        this.apartmentOwnerRepository = apartmentOwnerRepository;
        this.apartmentRepository = apartmentRepository;
        this.personRepository = personRepository;
    }

    public List<ApartmentOwnerResponse> findAll() {
        return apartmentOwnerRepository.findAllByOrderByApartmentIdAscActiveFromDesc()
                .stream().map(ApartmentOwnerResponse::from).toList();
    }

    public List<ApartmentOwnerResponse> findByApartmentId(Long apartmentId) {
        if (!apartmentRepository.existsById(apartmentId)) {
            throw new ResourceNotFoundException("Apartment not found: " + apartmentId);
        }
        return apartmentOwnerRepository.findByApartmentIdOrderByActiveFromDesc(apartmentId)
                .stream().map(ApartmentOwnerResponse::from).toList();
    }

    public List<ApartmentOwnerResponse> findByPersonId(Long personId) {
        if (!personRepository.existsById(personId)) {
            throw new ResourceNotFoundException("Person not found: " + personId);
        }
        return apartmentOwnerRepository.findByPersonIdOrderByActiveFromDesc(personId)
                .stream().map(ApartmentOwnerResponse::from).toList();
    }

    @Transactional
    public ApartmentOwnerResponse add(ApartmentOwnerRequest request) {
        if (!apartmentRepository.existsById(request.apartmentId())) {
            throw new ResourceNotFoundException("Apartment not found: " + request.apartmentId());
        }
        if (!personRepository.existsById(request.personId())) {
            throw new ResourceNotFoundException("Person not found: " + request.personId());
        }
        if (request.activeFrom() == null) {
            throw new IllegalArgumentException("activeFrom is required.");
        }
        validateDateRange(request.activeFrom(), request.activeTo());

        if (apartmentOwnerRepository.existsByApartmentIdAndPersonIdAndActiveFrom(
                request.apartmentId(), request.personId(), request.activeFrom())) {
            throw new ConflictException("Ownership record already exists for this start date.");
        }
        if (request.activeTo() == null
                && apartmentOwnerRepository.existsByApartmentIdAndActiveToIsNull(request.apartmentId())) {
            throw new ConflictException("Apartment already has a current owner.");
        }

        ApartmentOwner owner = new ApartmentOwner();
        owner.setApartmentId(request.apartmentId());
        owner.setPersonId(request.personId());
        owner.setActiveFrom(request.activeFrom());
        owner.setActiveTo(request.activeTo());
        return ApartmentOwnerResponse.from(apartmentOwnerRepository.save(owner));
    }

    @Transactional
    public ApartmentOwnerResponse endOwnership(
            Long apartmentId,
            Long personId,
            LocalDate activeFrom,
            LocalDate activeTo) {
        if (activeTo == null) {
            throw new IllegalArgumentException("activeTo is required to end ownership.");
        }
        validateDateRange(activeFrom, activeTo);
        ApartmentOwnerId id = new ApartmentOwnerId(apartmentId, personId, activeFrom);
        ApartmentOwner owner = apartmentOwnerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ownership record not found."));
        if (owner.getActiveTo() != null) {
            throw new ConflictException("Ownership record has already ended.");
        }
        owner.setActiveTo(activeTo);
        return ApartmentOwnerResponse.from(apartmentOwnerRepository.save(owner));
    }

    private void validateDateRange(LocalDate from, LocalDate to) {
        if (from != null && to != null && to.isBefore(from)) {
            throw new IllegalArgumentException("activeTo must not be before activeFrom.");
        }
    }
}