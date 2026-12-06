package vn.bluemoon.api.resident.household;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.bluemoon.api.apartment.ApartmentRepository;
import vn.bluemoon.api.resident.person.PersonRepository;

@Service
@Transactional(readOnly = true)
public class HouseholdService {

    private final HouseholdRepository householdRepository;
    private final HouseholdResidentRepository householdResidentRepository;
    private final ApartmentRepository apartmentRepository;
    private final PersonRepository personRepository;

    public HouseholdService(
            HouseholdRepository householdRepository,
            HouseholdResidentRepository householdResidentRepository,
            ApartmentRepository apartmentRepository,
            PersonRepository personRepository) {
        this.householdRepository = householdRepository;
        this.householdResidentRepository = householdResidentRepository;
        this.apartmentRepository = apartmentRepository;
        this.personRepository = personRepository;
    }

    public List<HouseholdResponse> findAll(Long apartmentId) {
        List<Household> list = (apartmentId != null)
                ? householdRepository.findByApartmentIdOrderByActiveFromDesc(apartmentId)
                : householdRepository.findAllByOrderByIdDesc();
        return list.stream().map(HouseholdResponse::from).toList();
    }

    public HouseholdResponse findById(Long id) {
        Household household = householdRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Household not found: " + id));
        return HouseholdResponse.from(household);
    }

    @Transactional
    public HouseholdResponse create(HouseholdRequest request) {
        if (!apartmentRepository.existsById(request.apartmentId())) {
            throw new IllegalArgumentException("Apartment not found: " + request.apartmentId());
        }
        validateDateRange(request.activeFrom(), request.activeTo());

        String targetStatus = request.status() != null ? request.status() : "ACTIVE";
        if ("ACTIVE".equals(targetStatus)
                && householdRepository.existsByApartmentIdAndStatus(request.apartmentId(), "ACTIVE")) {
            throw new IllegalArgumentException("Apartment already has an ACTIVE household.");
        }

        Household household = new Household();
        household.setApartmentId(request.apartmentId());
        household.setHouseholdCode(request.householdCode().trim().toUpperCase());
        household.setActiveFrom(request.activeFrom());
        household.setActiveTo(request.activeTo());
        household.setStatus(targetStatus);
        return HouseholdResponse.from(householdRepository.save(household));
    }

    @Transactional
    public HouseholdResponse update(Long id, HouseholdRequest request) {
        Household household = householdRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Household not found: " + id));
        if (!apartmentRepository.existsById(request.apartmentId())) {
            throw new IllegalArgumentException("Apartment not found: " + request.apartmentId());
        }
        validateDateRange(request.activeFrom(), request.activeTo());

        String targetStatus = request.status() != null ? request.status() : household.getStatus();
        if ("ACTIVE".equals(targetStatus)
                && householdRepository.existsByApartmentIdAndStatusAndIdNot(request.apartmentId(), "ACTIVE", id)) {
            throw new IllegalArgumentException("Apartment already has another ACTIVE household.");
        }

        household.setApartmentId(request.apartmentId());
        household.setHouseholdCode(request.householdCode().trim().toUpperCase());
        household.setActiveFrom(request.activeFrom());
        household.setActiveTo(request.activeTo());
        household.setStatus(targetStatus);
        return HouseholdResponse.from(householdRepository.save(household));
    }

    @Transactional
    public HouseholdResponse deactivate(Long id, LocalDate activeTo) {
        Household household = householdRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Household not found: " + id));
        LocalDate endDate = activeTo != null ? activeTo : LocalDate.now();
        validateDateRange(household.getActiveFrom(), endDate);
        household.setStatus("INACTIVE");
        household.setActiveTo(endDate);
        return HouseholdResponse.from(householdRepository.save(household));
    }

    public List<HouseholdResidentResponse> getResidents(Long householdId) {
        if (!householdRepository.existsById(householdId)) {
            throw new IllegalArgumentException("Household not found: " + householdId);
        }
        return householdResidentRepository.findByHouseholdIdOrderByActiveFromDesc(householdId)
                .stream().map(HouseholdResidentResponse::from).toList();
    }

    @Transactional
    public HouseholdResidentResponse addResident(HouseholdResidentRequest request) {
        if (!householdRepository.existsById(request.householdId())) {
            throw new IllegalArgumentException("Household not found: " + request.householdId());
        }
        if (!personRepository.existsById(request.personId())) {
            throw new IllegalArgumentException("Person not found: " + request.personId());
        }
        validateDateRange(request.activeFrom(), request.activeTo());

        if (householdResidentRepository.existsByHouseholdIdAndPersonIdAndActiveFrom(
                request.householdId(), request.personId(), request.activeFrom())) {
            throw new IllegalArgumentException("Resident period already exists for this start date.");
        }

        HouseholdResident resident = new HouseholdResident();
        resident.setHouseholdId(request.householdId());
        resident.setPersonId(request.personId());
        resident.setRelationship(trimToNull(request.relationship()));
        resident.setActiveFrom(request.activeFrom());
        resident.setActiveTo(request.activeTo());
        return HouseholdResidentResponse.from(householdResidentRepository.save(resident));
    }

    @Transactional
    public HouseholdResidentResponse updateResidentPeriod(
            Long householdId,
            Long personId,
            LocalDate activeFrom,
            LocalDate activeTo,
            String relationship) {
        validateDateRange(activeFrom, activeTo);
        HouseholdResidentId id = new HouseholdResidentId(householdId, personId, activeFrom);
        HouseholdResident resident = householdResidentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Household resident record not found."));

        resident.setActiveTo(activeTo);
        if (relationship != null) {
            resident.setRelationship(trimToNull(relationship));
        }
        return HouseholdResidentResponse.from(householdResidentRepository.save(resident));
    }

    private void validateDateRange(LocalDate from, LocalDate to) {
        if (from != null && to != null && to.isBefore(from)) {
            throw new IllegalArgumentException("activeTo must not be before activeFrom.");
        }
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}