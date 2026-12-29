package com.fitforge.persistence.interfaces;

import com.fitforge.domain.workouts.WorkoutAssignment;

import java.util.List;
import java.util.Optional;


public interface WorkoutAssignmentRepository {

    WorkoutAssignment save(WorkoutAssignment assignment);

    Optional<WorkoutAssignment> findById(Long id);

    List<WorkoutAssignment> findByClientId(Long clientId);

    List<WorkoutAssignment> findByAssignedById(Long coachId);

    List<WorkoutAssignment> findActiveByClientId(Long clientId);

    boolean existsById(Long id);

    /** Whether any assignment, completed or not, still uses the workout. */
    boolean existsByWorkoutId(Long workoutId);

    void deleteById(Long id);

    /** Deletes every assignment the coach gave the client, completed ones included. Returns how many. */
    int deleteByClientIdAndAssignedById(Long clientId, Long coachId);
}
