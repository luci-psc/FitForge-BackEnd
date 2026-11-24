package com.fitforge.persistence.impl;

import com.fitforge.persistence.interfaces.WorkoutAssignmentRepository;
import com.fitforge.domain.workouts.WorkoutAssignment;
import com.fitforge.exceptions.NotFoundException;
import com.fitforge.persistence.CoachEntity;
import com.fitforge.persistence.IndividualUserEntity;
import com.fitforge.persistence.WorkoutAssignmentEntity;
import com.fitforge.persistence.WorkoutEntity;
import com.fitforge.persistence.mapper.WorkoutAssignmentEntityMapper;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Stores workout assignments with JPA. Package-private: the application depends on
 * {@link WorkoutAssignmentRepository}, never on this class.
 */
@Repository
@RequiredArgsConstructor
class WorkoutAssignmentRepositoryImpl implements WorkoutAssignmentRepository {

    private final EntityManager entityManager;
    private final WorkoutAssignmentEntityMapper workoutAssignmentEntityMapper;

    @Override
    public WorkoutAssignment save(WorkoutAssignment assignment) {
        WorkoutAssignmentEntity entity = assignment.getId() == null
                ? new WorkoutAssignmentEntity()
                : entityManager.find(WorkoutAssignmentEntity.class, assignment.getId());

        if (entity == null) {
            throw new NotFoundException("Workout assignment", assignment.getId());
        }

        entity.setWorkout(require(WorkoutEntity.class,
                assignment.getWorkout().getId(), "Workout"));
        entity.setClient(require(IndividualUserEntity.class,
                assignment.getClient().getPerson().getId(), "Individual user"));
        entity.setAssignedBy(require(CoachEntity.class,
                assignment.getAssignedBy().getPerson().getId(), "Coach"));

        workoutAssignmentEntityMapper.updateEntity(entity, assignment);

        if (assignment.getId() == null) {
            entityManager.persist(entity);
        }
        entityManager.flush();

        return workoutAssignmentEntityMapper.toDomain(entity);
    }

    /** Loads a row the assignment points at, failing loudly if it is gone. */
    private <T> T require(Class<T> type, Long id, String name) {
        T found = id == null ? null : entityManager.find(type, id);
        if (found == null) {
            throw new NotFoundException(name, id);
        }
        return found;
    }

    @Override
    public Optional<WorkoutAssignment> findById(Long id) {
        return Optional.ofNullable(entityManager.find(WorkoutAssignmentEntity.class, id))
                .map(workoutAssignmentEntityMapper::toDomain);
    }

    @Override
    public List<WorkoutAssignment> findByClientId(Long clientId) {
        return query("select a from WorkoutAssignmentEntity a where a.client.id = :clientId")
                .setParameter("clientId", clientId)
                .getResultList()
                .stream()
                .map(workoutAssignmentEntityMapper::toDomain)
                .toList();
    }

    @Override
    public List<WorkoutAssignment> findByAssignedById(Long coachId) {
        return query("select a from WorkoutAssignmentEntity a where a.assignedBy.id = :coachId")
                .setParameter("coachId", coachId)
                .getResultList()
                .stream()
                .map(workoutAssignmentEntityMapper::toDomain)
                .toList();
    }

    @Override
    public List<WorkoutAssignment> findActiveByClientId(Long clientId) {
        return query("""
                select a from WorkoutAssignmentEntity a
                where a.client.id = :clientId and a.completed = false
                """)
                .setParameter("clientId", clientId)
                .getResultList()
                .stream()
                .map(workoutAssignmentEntityMapper::toDomain)
                .toList();
    }

    @Override
    public List<WorkoutAssignment> findOverdue(LocalDate asOf) {
        return query("""
                select a from WorkoutAssignmentEntity a
                where a.completed = false and a.dueDate < :asOf
                """)
                .setParameter("asOf", asOf)
                .getResultList()
                .stream()
                .map(workoutAssignmentEntityMapper::toDomain)
                .toList();
    }

    @Override
    public void deleteById(Long id) {
        WorkoutAssignmentEntity entity = entityManager.find(WorkoutAssignmentEntity.class, id);
        if (entity != null) {
            entityManager.remove(entity);
        }
    }

    private TypedQuery<WorkoutAssignmentEntity> query(String jpql) {
        return entityManager.createQuery(jpql, WorkoutAssignmentEntity.class);
    }
}
