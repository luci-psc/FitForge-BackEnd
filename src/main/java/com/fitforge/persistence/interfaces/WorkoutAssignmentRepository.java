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

    void deleteById(Long id);
}
