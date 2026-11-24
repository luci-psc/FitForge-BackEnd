package com.fitforge.persistence.impl;

import com.fitforge.persistence.interfaces.CoachRepository;
import com.fitforge.domain.people.Coach;
import com.fitforge.domain.people.IndividualUser;
import com.fitforge.exceptions.NotFoundException;
import com.fitforge.persistence.CoachEntity;
import com.fitforge.persistence.IndividualUserEntity;
import com.fitforge.persistence.mapper.CoachEntityMapper;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Stores coaches with JPA. Package-private: the application depends on
 * {@link CoachRepository}, never on this class.
 */
@Repository
@RequiredArgsConstructor
class CoachRepositoryImpl implements CoachRepository {

    private final EntityManager entityManager;
    private final CoachEntityMapper coachEntityMapper;

    @Override
    public Coach save(Coach coach) {
        // A coach shares its id with its person, through @MapsId.
        Long id = coach.getPerson().getId();

        CoachEntity entity = id == null
                ? new CoachEntity()
                : entityManager.find(CoachEntity.class, id);

        if (entity == null) {
            throw new NotFoundException("Coach", id);
        }

        coachEntityMapper.updateEntity(entity, coach);

        if (id == null) {
            // The person cascades with PERSIST, and @MapsId takes the coach id from it.
            entityManager.persist(entity);
            entityManager.flush();
        }

        attachClients(entity, coach);
        entityManager.flush();

        return coachEntityMapper.toDomain(entity);
    }

    /**
     * Makes the stored coach-client links match the coach's client list.
     *
     * <p>The coach column lives on the client row, so this writes through the client entities.
     * {@code CoachEntity.clients} is only the inverse side; it is kept in step so that the
     * object graph in this transaction stays truthful.
     */
    private void attachClients(CoachEntity entity, Coach coach) {
        Set<Long> wanted = new LinkedHashSet<>();
        for (IndividualUser client : coach.getClients()) {
            Long clientId = client.getPerson().getId();
            if (clientId == null) {
                throw new IllegalArgumentException(
                        "A client must be stored before it can be assigned to a coach");
            }
            wanted.add(clientId);
        }

        for (IndividualUserEntity current : List.copyOf(entity.getClients())) {
            if (!wanted.contains(current.getId())) {
                current.setCoach(null);
                entity.getClients().remove(current);
            }
        }

        for (Long clientId : wanted) {
            IndividualUserEntity client = entityManager.find(IndividualUserEntity.class, clientId);
            if (client == null) {
                throw new NotFoundException("Individual user", clientId);
            }
            client.setCoach(entity);
            if (entity.getClients().stream()
                    .noneMatch(existing -> Objects.equals(existing.getId(), clientId))) {
                entity.getClients().add(client);
            }
        }
    }

    @Override
    public Optional<Coach> findById(Long id) {
        return Optional.ofNullable(entityManager.find(CoachEntity.class, id))
                .map(coachEntityMapper::toDomain);
    }

    @Override
    public Optional<Coach> findByPersonEmail(String email) {
        return entityManager
                .createQuery("select c from CoachEntity c where c.person.email = :email",
                        CoachEntity.class)
                .setParameter("email", email)
                .getResultStream()
                .findFirst()
                .map(coachEntityMapper::toDomain);
    }
}
