package com.fitforge.persistence.mapper;

import com.fitforge.domain.workouts.WorkoutAssignment;
import com.fitforge.persistence.WorkoutAssignmentEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WorkoutAssignmentEntityMapper {

    private final WorkoutEntityMapper workoutEntityMapper;
    private final IndividualUserEntityMapper individualUserEntityMapper;
    private final CoachEntityMapper coachEntityMapper;

    public WorkoutAssignment toDomain(WorkoutAssignmentEntity entity) {
        if (entity == null) {
            return null;
        }
        return new WorkoutAssignment(
                entity.getId(),
                workoutEntityMapper.toDomain(entity.getWorkout()),
                individualUserEntityMapper.toDomain(entity.getClient()),
                coachEntityMapper.toDomain(entity.getAssignedBy()),
                entity.getAssignedOn(),
                entity.getDueDate(),
                entity.isCompleted()
        );
    }

    /**
     * Copies the assignment's own fields onto the row.
     *
     * <p>Leaves {@code workout}, {@code client} and {@code assignedBy} alone: those are
     * references to rows that already exist, and the repository attaches them so that no
     * unnecessary loading happens.
     */
    public void updateEntity(WorkoutAssignmentEntity entity, WorkoutAssignment assignment) {
        entity.setAssignedOn(assignment.getAssignedOn());
        entity.setDueDate(assignment.getDueDate());
        entity.setCompleted(assignment.isCompleted());
    }
}
