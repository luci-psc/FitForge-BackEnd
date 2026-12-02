package com.fitforge.persistence.interfaces;

import com.fitforge.domain.people.Person;
import com.fitforge.enums.RoleType;

import java.util.List;
import java.util.Optional;

public interface PersonRepository {

    Person save(Person person);

    Optional<Person> findById(Long id);

    Optional<Person> findByEmail(String email);

    boolean existsByEmail(String email);

    List<Person> findByRole(RoleType type);

    List<Person> findClientsOfCoach(Long coachId);

    void deleteById(Long id);
}
