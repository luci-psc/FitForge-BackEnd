package com.fitforge.persistence.impl;

import com.fitforge.persistence.interfaces.PersonRepository;
import com.fitforge.domain.people.Person;
import com.fitforge.exceptions.NotFoundException;
import com.fitforge.persistence.PersonEntity;
import com.fitforge.persistence.mapper.PersonEntityMapper;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Stores people with JPA. Package-private: the application depends on
 * {@link PersonRepository}, never on this class.
 */
@Repository
@RequiredArgsConstructor
class PersonRepositoryImpl implements PersonRepository {

    private final EntityManager entityManager;
    private final PersonEntityMapper personEntityMapper;

    @Override
    public Person save(Person person) {
        PersonEntity entity = person.getId() == null
                ? new PersonEntity()
                : entityManager.find(PersonEntity.class, person.getId());

        if (entity == null) {
            throw new NotFoundException("Person", person.getId());
        }

        personEntityMapper.updateEntity(entity, person);

        if (person.getId() == null) {
            entityManager.persist(entity);
        }
        entityManager.flush();

        return personEntityMapper.toDomain(entity);
    }

    @Override
    public Optional<Person> findById(Long id) {
        return Optional.ofNullable(entityManager.find(PersonEntity.class, id))
                .map(personEntityMapper::toDomain);
    }

    @Override
    public Optional<Person> findByEmail(String email) {
        return entityManager
                .createQuery("select p from PersonEntity p where p.email = :email",
                        PersonEntity.class)
                .setParameter("email", email)
                .getResultStream()
                .findFirst()
                .map(personEntityMapper::toDomain);
    }

    @Override
    public boolean existsByEmail(String email) {
        return entityManager
                .createQuery("select count(p) from PersonEntity p where p.email = :email",
                        Long.class)
                .setParameter("email", email)
                .getSingleResult() > 0;
    }
}
