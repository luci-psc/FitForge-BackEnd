package com.fitforge.persistence.interfaces;

import com.fitforge.domain.workouts.WorkoutAssignment;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * The business layer's view of workout-assignment storage.
 *
 * @see WorkoutRepository for why these interfaces are hand-written
 */
public interface WorkoutAssignmentRepository {

    /**
     * Stores the assignment and returns it as it now stands.
     *
     * <p>The workout, client and coach it refers to must already exist; only the assignment
     * itself is written.
     */
    WorkoutAssignment save(WorkoutAssignment assignment);

    Optional<WorkoutAssignment> findById(Long id);

    List<WorkoutAssignment> findByClientId(Long clientId);

    List<WorkoutAssignment> findByAssignedById(Long coachId);

    /** Assignments the client has not completed yet. */
    List<WorkoutAssignment> findActiveByClientId(Long clientId);

    /** Assignments nobody completed whose due date has passed. */
    List<WorkoutAssignment> findOverdue(LocalDate asOf);

    void deleteById(Long id);
}
