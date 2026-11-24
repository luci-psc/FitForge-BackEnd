package com.fitforge.persistence.impl;

import com.fitforge.persistence.interfaces.WorkoutRepository;
import com.fitforge.domain.workouts.Workout;
import com.fitforge.exceptions.NotFoundException;
import com.fitforge.persistence.PersonEntity;
import com.fitforge.persistence.WorkoutEntity;
import com.fitforge.persistence.mapper.WorkoutEntityMapper;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Stores workouts with JPA. Package-private: the application depends on
 * {@link WorkoutRepository}, never on this class.
 */
@Repository
@RequiredArgsConstructor
class WorkoutRepositoryImpl implements WorkoutRepository {

    private final EntityManager entityManager;
    private final WorkoutEntityMapper workoutEntityMapper;

    @Override
    public Workout save(Workout workout) {
        WorkoutEntity entity = workout.getId() == null
                ? new WorkoutEntity()
                : entityManager.find(WorkoutEntity.class, workout.getId());

        if (entity == null) {
            throw new NotFoundException("Workout", workout.getId());
        }

        Long authorId = workout.getAuthor().getId();
        PersonEntity author = entityManager.find(PersonEntity.class, authorId);
        if (author == null) {
            throw new NotFoundException("Person", authorId);
        }
        entity.setAuthor(author);

        // Reuses the rows of exercises that survived the change, so orphanRemoval
        // only deletes the ones that really went away.
        workoutEntityMapper.updateEntity(entity, workout);

        if (workout.getId() == null) {
            entityManager.persist(entity);
        }
        entityManager.flush();

        return workoutEntityMapper.toDomain(entity);
    }

    @Override
    public Optional<Workout> findById(Long id) {
        return Optional.ofNullable(entityManager.find(WorkoutEntity.class, id))
                .map(workoutEntityMapper::toDomain);
    }

    @Override
    public List<Workout> findByAuthorId(Long authorId) {
        return entityManager
                .createQuery("select w from WorkoutEntity w where w.author.id = :authorId",
                        WorkoutEntity.class)
                .setParameter("authorId", authorId)
                .getResultList()
                .stream()
                .map(workoutEntityMapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsById(Long id) {
        return entityManager
                .createQuery("select count(w) from WorkoutEntity w where w.id = :id", Long.class)
                .setParameter("id", id)
                .getSingleResult() > 0;
    }

    @Override
    public void deleteById(Long id) {
        // Loads the row and removes it, rather than issuing a bulk delete, so that the
        // cascade to its exercises still happens.
        WorkoutEntity entity = entityManager.find(WorkoutEntity.class, id);
        if (entity != null) {
            entityManager.remove(entity);
        }
    }
}
