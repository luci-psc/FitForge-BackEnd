package com.fitforge.persistence.mapper;

import com.fitforge.domain.workouts.WorkoutAssignment;
import com.fitforge.persistence.WorkoutAssignmentEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WorkoutAssignmentEntityMapper {

    private final WorkoutEntityMapper workoutEntityMapper;
    private final PersonEntityMapper personEntityMapper;

    public WorkoutAssignment toDomain(WorkoutAssignmentEntity entity) {
        if (entity == null) {
            return null;
        }
        return new WorkoutAssignment(
                entity.getId(),
                workoutEntityMapper.toDomain(entity.getWorkout()),
                personEntityMapper.toDomainWithoutRoles(entity.getClient().getPerson()),
                personEntityMapper.toDomainWithoutRoles(entity.getAssignedBy().getPerson()),
                entity.getAssignedOn(),
                entity.getDueDate(),
                entity.isCompleted()
        );
    }

    public void updateEntity(WorkoutAssignmentEntity entity, WorkoutAssignment assignment) {
        entity.setAssignedOn(assignment.getAssignedOn());
        entity.setDueDate(assignment.getDueDate());
        entity.setCompleted(assignment.isCompleted());
    }
}
