package com.fitforge.persistence.impl;

import com.fitforge.persistence.interfaces.IndividualUserRepository;
import com.fitforge.domain.people.IndividualUser;
import com.fitforge.exceptions.NotFoundException;
import com.fitforge.persistence.IndividualUserEntity;
import com.fitforge.persistence.mapper.IndividualUserEntityMapper;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Stores individual users with JPA. Package-private: the application depends on
 * {@link IndividualUserRepository}, never on this class.
 */
@Repository
@RequiredArgsConstructor
class IndividualUserRepositoryImpl implements IndividualUserRepository {

    private final EntityManager entityManager;
    private final IndividualUserEntityMapper individualUserEntityMapper;

    @Override
    public IndividualUser save(IndividualUser individualUser) {
        // A client shares its id with its person, through @MapsId.
        Long id = individualUser.getPerson().getId();

        IndividualUserEntity entity = id == null
                ? new IndividualUserEntity()
                : entityManager.find(IndividualUserEntity.class, id);

        if (entity == null) {
            throw new NotFoundException("Individual user", id);
        }

        individualUserEntityMapper.updateEntity(entity, individualUser);

        if (id == null) {
            entityManager.persist(entity);
        }
        entityManager.flush();

        return individualUserEntityMapper.toDomain(entity);
    }

    @Override
    public Optional<IndividualUser> findById(Long id) {
        return Optional.ofNullable(entityManager.find(IndividualUserEntity.class, id))
                .map(individualUserEntityMapper::toDomain);
    }

    @Override
    public List<IndividualUser> findByCoachId(Long coachId) {
        return entityManager
                .createQuery("select u from IndividualUserEntity u where u.coach.id = :coachId",
                        IndividualUserEntity.class)
                .setParameter("coachId", coachId)
                .getResultList()
                .stream()
                .map(individualUserEntityMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<IndividualUser> findByPersonEmail(String email) {
        return entityManager
                .createQuery("select u from IndividualUserEntity u where u.person.email = :email",
                        IndividualUserEntity.class)
                .setParameter("email", email)
                .getResultStream()
                .findFirst()
                .map(individualUserEntityMapper::toDomain);
    }
}
