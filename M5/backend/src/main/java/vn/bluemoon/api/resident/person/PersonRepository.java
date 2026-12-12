package vn.bluemoon.api.resident.person;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonRepository extends JpaRepository<Person, Long> {

    List<Person> findByDisplayNameContainingIgnoreCaseOrderByDisplayNameAsc(String displayName);

    List<Person> findAllByOrderByDisplayNameAsc();
}