package com.fitforge.persistence.impl;

import com.fitforge.persistence.interfaces.WorkoutAssignmentRepository;
import com.fitforge.domain.workouts.WorkoutAssignment;
import com.fitforge.persistence.CoachEntity;
import com.fitforge.persistence.IndividualUserEntity;
import com.fitforge.persistence.WorkoutAssignmentEntity;
import com.fitforge.persistence.WorkoutEntity;
import com.fitforge.persistence.mapper.WorkoutAssignmentEntityMapper;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Stores workout assignments with JPA. Package-private: the application depends on
 * {@link WorkoutAssignmentRepository}, never on this class.
 */
@Repository
@RequiredArgsConstructor
class WorkoutAssignmentRepositoryImpl implements WorkoutAssignmentRepository {

    private static final String FETCH_ASSIGNMENT = """
            select a from WorkoutAssignmentEntity a
            left join fetch a.workout w
            left join fetch w.exercises
            left join fetch w.author
            left join fetch a.client client
            left join fetch client.person
            left join fetch a.assignedBy coach
            left join fetch coach.person
            """;

    private final EntityManager entityManager;
    private final EntityLookup entityLookup;
    private final WorkoutAssignmentEntityMapper workoutAssignmentEntityMapper;

    @Override
    public WorkoutAssignment save(WorkoutAssignment assignment) {
        WorkoutAssignmentEntity entity = entityLookup.existingOrNew(
                WorkoutAssignmentEntity.class, assignment.getId(), "Workout assignment",
                WorkoutAssignmentEntity::new);

        entity.setWorkout(entityLookup.require(WorkoutEntity.class,
                assignment.getWorkout().getId(), "Workout"));
        entity.setClient(entityLookup.require(IndividualUserEntity.class,
                assignment.getClient().getId(), "Individual user"));
        entity.setAssignedBy(entityLookup.require(CoachEntity.class,
                assignment.getAssignedBy().getId(), "Coach"));

        workoutAssignmentEntityMapper.updateEntity(entity, assignment);

        if (assignment.getId() == null) {
            entityManager.persist(entity);
        }
        entityManager.flush();

        return workoutAssignmentEntityMapper.toDomain(entity);
    }

    @Override
    public Optional<WorkoutAssignment> findById(Long id) {
        return query(FETCH_ASSIGNMENT + "where a.id = :id")
                .setParameter("id", id)
                .getResultStream()
                .findFirst()
                .map(workoutAssignmentEntityMapper::toDomain);
    }

    @Override
    public List<WorkoutAssignment> findByClientId(Long clientId) {
        return query(FETCH_ASSIGNMENT + "where a.client.id = :clientId")
                .setParameter("clientId", clientId)
                .getResultList()
                .stream()
                .map(workoutAssignmentEntityMapper::toDomain)
                .toList();
    }

    @Override
    public List<WorkoutAssignment> findByAssignedById(Long coachId) {
        return query(FETCH_ASSIGNMENT + "where a.assignedBy.id = :coachId")
                .setParameter("coachId", coachId)
                .getResultList()
                .stream()
                .map(workoutAssignmentEntityMapper::toDomain)
                .toList();
    }

    @Override
    public List<WorkoutAssignment> findActiveByClientId(Long clientId) {
        return query(FETCH_ASSIGNMENT + "where a.client.id = :clientId and a.completed = false")
                .setParameter("clientId", clientId)
                .getResultList()
                .stream()
                .map(workoutAssignmentEntityMapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsById(Long id) {
        return entityManager
                .createQuery("select count(a) from WorkoutAssignmentEntity a where a.id = :id",
                        Long.class)
                .setParameter("id", id)
                .getSingleResult() > 0;
    }

    @Override
    public boolean existsByWorkoutId(Long workoutId) {
        return entityManager
                .createQuery("select count(a) from WorkoutAssignmentEntity a where a.workout.id = :workoutId",
                        Long.class)
                .setParameter("workoutId", workoutId)
                .getSingleResult() > 0;
    }

    @Override
    public void deleteById(Long id) {
        WorkoutAssignmentEntity entity = entityManager.find(WorkoutAssignmentEntity.class, id);
        if (entity != null) {
            entityManager.remove(entity);
        }
    }

    @Override
    public int deleteByClientIdAndAssignedById(Long clientId, Long coachId) {
        // Bulk delete: flush pending changes first so the statement sees them, and clear
        // afterwards so no deleted assignment stays cached in this persistence context.
        entityManager.flush();
        int deleted = entityManager
                .createQuery("delete from WorkoutAssignmentEntity a "
                        + "where a.client.id = :clientId and a.assignedBy.id = :coachId")
                .setParameter("clientId", clientId)
                .setParameter("coachId", coachId)
                .executeUpdate();
        entityManager.clear();
        return deleted;
    }

    private TypedQuery<WorkoutAssignmentEntity> query(String jpql) {
        return entityManager.createQuery(jpql, WorkoutAssignmentEntity.class);
    }
}
