package com.fitforge.persistence.impl;

import com.fitforge.domain.people.IndividualUser;
import com.fitforge.domain.people.Person;
import com.fitforge.enums.RoleType;
import com.fitforge.persistence.CoachEntity;
import com.fitforge.persistence.IndividualUserEntity;
import com.fitforge.persistence.PersonEntity;
import com.fitforge.persistence.interfaces.PersonRepository;
import com.fitforge.persistence.mapper.PersonEntityMapper;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
class PersonRepositoryImpl implements PersonRepository {

    private static final String FETCH_PERSON = """
            select p from PersonEntity p
            left join fetch p.coachRole coachRole
            left join fetch p.individualUserRole individualUserRole
            """;

    private final EntityManager entityManager;
    private final EntityLookup entityLookup;
    private final PersonEntityMapper personEntityMapper;

    @Override
    public Person save(Person person) {
        PersonEntity entity = entityLookup.existingOrNew(
                PersonEntity.class, person.getId(), "Person", PersonEntity::new);

        personEntityMapper.updateEntity(entity, person);

        if (person.getId() == null) {
            entityManager.persist(entity);
            entityManager.flush();
        }

        reconcileCoachRole(entity, person);
        reconcileIndividualUserRole(entity, person);
        entityManager.flush();

        return personEntityMapper.toDomain(entity);
    }

    private void reconcileCoachRole(PersonEntity entity, Person person) {
        boolean wanted = person.hasRole(RoleType.COACH);

        if (wanted && entity.getCoachRole() == null) {
            CoachEntity role = new CoachEntity();
            role.setPerson(entity);
            entityManager.persist(role);
            entity.setCoachRole(role);
        } else if (!wanted && entity.getCoachRole() != null) {
            entityManager.remove(entity.getCoachRole());
            entity.setCoachRole(null);
        }
    }

    private void reconcileIndividualUserRole(PersonEntity entity, Person person) {
        Optional<IndividualUser> wanted = person.individualUser();

        if (wanted.isEmpty()) {
            if (entity.getIndividualUserRole() != null) {
                entityManager.remove(entity.getIndividualUserRole());
                entity.setIndividualUserRole(null);
            }
            return;
        }

        IndividualUser individualUser = wanted.get();
        IndividualUserEntity role = entity.getIndividualUserRole();
        if (role == null) {
            role = new IndividualUserEntity();
            role.setPerson(entity);
        }

        role.setHeight(individualUser.getHeight());
        role.setWeight(individualUser.getWeight());
        role.setAge(individualUser.getAge());
        role.setCoachId(individualUser.getCoachId());

        if (entity.getIndividualUserRole() == null) {
            entityManager.persist(role);
            entity.setIndividualUserRole(role);
        }
    }

    @Override
    public Optional<Person> findById(Long id) {
        return query(FETCH_PERSON + "where p.id = :id")
                .setParameter("id", id)
                .getResultStream()
                .findFirst()
                .map(personEntityMapper::toDomain);
    }

    @Override
    public Optional<Person> findByEmail(String email) {
        return query(FETCH_PERSON + "where p.email = :email")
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

    @Override
    public List<Person> findByRole(RoleType type) {
        String condition = switch (type) {
            case COACH -> "where coachRole is not null";
            case INDIVIDUAL_USER -> "where individualUserRole is not null";
        };

        return query(FETCH_PERSON + condition)
                .getResultList()
                .stream()
                .map(personEntityMapper::toDomain)
                .toList();
    }

    @Override
    public List<Person> findClientsOfCoach(Long coachId) {
        return query(FETCH_PERSON + "where individualUserRole.coachId = :coachId")
                .setParameter("coachId", coachId)
                .getResultList()
                .stream()
                .map(personEntityMapper::toDomain)
                .toList();
    }

    @Override
    public void deleteById(Long id) {
        PersonEntity entity = entityManager.find(PersonEntity.class, id);
        if (entity != null) {
            entityManager.remove(entity);
        }
    }

    private TypedQuery<PersonEntity> query(String jpql) {
        return entityManager.createQuery(jpql, PersonEntity.class);
    }
}
