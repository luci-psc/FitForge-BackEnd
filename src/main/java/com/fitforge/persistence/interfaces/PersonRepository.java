package com.fitforge.persistence.interfaces;

import com.fitforge.domain.people.Person;

import java.util.Optional;

/**
 * The business layer's view of person storage.
 *
 * @see WorkoutRepository for why these interfaces are hand-written
 */
public interface PersonRepository {

    Person save(Person person);

    Optional<Person> findById(Long id);

    Optional<Person> findByEmail(String email);

    boolean existsByEmail(String email);
}
