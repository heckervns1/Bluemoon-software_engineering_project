package vn.bluemoon.api.resident.person;

import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.bluemoon.api.common.ResourceNotFoundException;

@Service
@Transactional(readOnly = true)
public class PersonService {

    private static final Set<String> ALLOWED_STATUSES = Set.of("ACTIVE", "INACTIVE");

    private final PersonRepository personRepository;

    public PersonService(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    public List<PersonResponse> findAll(String query) {
        List<Person> list = (query == null || query.isBlank())
                ? personRepository.findAllByOrderByDisplayNameAsc()
                : personRepository.findByDisplayNameContainingIgnoreCaseOrderByDisplayNameAsc(query.trim());
        return list.stream().map(PersonResponse::from).toList();
    }

    public PersonResponse findById(Long id) {
        Person person = personRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Person not found: " + id));
        return PersonResponse.from(person);
    }

    @Transactional
    public PersonResponse create(PersonRequest request) {
        String displayName = normalizeDisplayName(request.displayName());
        String status = normalizeStatus(request.status() != null ? request.status() : "ACTIVE");

        Person person = new Person();
        person.setDisplayName(displayName);
        person.setStatus(status);
        return PersonResponse.from(personRepository.save(person));
    }

    @Transactional
    public PersonResponse update(Long id, PersonRequest request) {
        Person person = personRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Person not found: " + id));

        person.setDisplayName(normalizeDisplayName(request.displayName()));
        if (request.status() != null) {
            person.setStatus(normalizeStatus(request.status()));
        }
        return PersonResponse.from(personRepository.save(person));
    }

    @Transactional
    public PersonResponse deactivate(Long id) {
        Person person = personRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Person not found: " + id));
        person.setStatus("INACTIVE");
        return PersonResponse.from(personRepository.save(person));
    }

    private String normalizeDisplayName(String rawName) {
        if (rawName == null || rawName.isBlank()) {
            throw new IllegalArgumentException("Display name is required.");
        }
        return rawName.trim();
    }

    private String normalizeStatus(String rawStatus) {
        String normalized = rawStatus.trim().toUpperCase();
        if (!ALLOWED_STATUSES.contains(normalized)) {
            throw new IllegalArgumentException("Unsupported person status: " + rawStatus);
        }
        return normalized;
    }
}