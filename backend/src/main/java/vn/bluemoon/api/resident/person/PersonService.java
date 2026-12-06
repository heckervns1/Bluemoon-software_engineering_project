package vn.bluemoon.api.resident.person;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class PersonService {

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
                .orElseThrow(() -> new IllegalArgumentException("Person not found: " + id));
        return PersonResponse.from(person);
    }

    @Transactional
    public PersonResponse create(PersonRequest request) {
        Person person = new Person();
        person.setDisplayName(request.displayName().trim());
        person.setStatus(request.status() != null ? request.status() : "ACTIVE");
        return PersonResponse.from(personRepository.save(person));
    }

    @Transactional
    public PersonResponse update(Long id, PersonRequest request) {
        Person person = personRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Person not found: " + id));
        person.setDisplayName(request.displayName().trim());
        if (request.status() != null) {
            person.setStatus(request.status());
        }
        return PersonResponse.from(personRepository.save(person));
    }

    @Transactional
    public PersonResponse deactivate(Long id) {
        Person person = personRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Person not found: " + id));
        person.setStatus("INACTIVE");
        return PersonResponse.from(personRepository.save(person));
    }
}