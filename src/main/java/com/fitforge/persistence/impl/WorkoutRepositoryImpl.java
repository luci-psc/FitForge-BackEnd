package com.fitforge.persistence.impl;

import com.fitforge.persistence.interfaces.WorkoutRepository;
import com.fitforge.domain.workouts.Workout;
import com.fitforge.persistence.PersonEntity;
import com.fitforge.persistence.WorkoutEntity;
import com.fitforge.persistence.mapper.WorkoutEntityMapper;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
class WorkoutRepositoryImpl implements WorkoutRepository {

    private static final String FETCH_WORKOUT = """
            select w from WorkoutEntity w
            left join fetch w.exercises
            left join fetch w.author
            """;

    private final EntityManager entityManager;
    private final EntityLookup entityLookup;
    private final WorkoutEntityMapper workoutEntityMapper;

    @Override
    public Workout save(Workout workout) {
        WorkoutEntity entity = entityLookup.existingOrNew(
                WorkoutEntity.class, workout.getId(), "Workout", WorkoutEntity::new);

        entity.setAuthor(entityLookup.require(
                PersonEntity.class, workout.getAuthor().getId(), "Person"));

        workoutEntityMapper.updateEntity(entity, workout);

        if (workout.getId() == null) {
            entityManager.persist(entity);
        }
        entityManager.flush();

        return workoutEntityMapper.toDomain(entity);
    }

    @Override
    public Optional<Workout> findById(Long id) {
        return entityManager
                .createQuery(FETCH_WORKOUT + "where w.id = :id", WorkoutEntity.class)
                .setParameter("id", id)
                .getResultStream()
                .findFirst()
                .map(workoutEntityMapper::toDomain);
    }

    @Override
    public List<Workout> findByAuthorId(Long authorId) {
        return entityManager
                .createQuery(FETCH_WORKOUT + "where w.author.id = :authorId",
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
        WorkoutEntity entity = entityManager.find(WorkoutEntity.class, id);
        if (entity != null) {
            entityManager.remove(entity);
        }
    }
}
