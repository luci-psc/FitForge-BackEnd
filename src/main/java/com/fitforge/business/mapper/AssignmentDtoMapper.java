package com.fitforge.business.mapper;

import com.fitforge.business.dto.retrieve.GetAssignmentResponse;
import com.fitforge.domain.workouts.WorkoutAssignment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AssignmentDtoMapper {

    private final WorkoutDtoMapper workoutDtoMapper;

    public GetAssignmentResponse toResponse(WorkoutAssignment assignment) {
        if (assignment == null) {
            return null;
        }
        return new GetAssignmentResponse(
                assignment.getId(),
                workoutDtoMapper.toResponse(assignment.getWorkout()),
                workoutDtoMapper.toResponse(assignment.getClient()),
                workoutDtoMapper.toResponse(assignment.getAssignedBy()),
                assignment.getAssignedOn(),
                assignment.getDueDate(),
                assignment.isCompleted(),
                assignment.isOverdue()
        );
    }
}
