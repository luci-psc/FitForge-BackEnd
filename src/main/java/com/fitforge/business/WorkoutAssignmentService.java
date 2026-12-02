package com.fitforge.business;

import com.fitforge.business.dto.create.CreateAssignmentRequest;
import com.fitforge.business.dto.update.UpdateAssignmentRequest;
import com.fitforge.domain.workouts.WorkoutAssignment;
import com.fitforge.persistence.readmodel.AssignmentSummary;

import java.util.List;


public interface WorkoutAssignmentService {


    WorkoutAssignment assign(Long coachId, CreateAssignmentRequest request);

    WorkoutAssignment getById(Long id);

    List<WorkoutAssignment> getByClient(Long clientId);

    List<WorkoutAssignment> getActiveByClient(Long clientId);

    List<WorkoutAssignment> getByCoach(Long coachId);

    List<AssignmentSummary> getOverdue();

    WorkoutAssignment reschedule(Long id, UpdateAssignmentRequest request);

    WorkoutAssignment complete(Long id);

    void delete(Long id);
}
