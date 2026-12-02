package com.fitforge.business;

import com.fitforge.business.dto.create.CreateAssignmentRequest;
import com.fitforge.business.dto.update.UpdateAssignmentRequest;
import com.fitforge.domain.people.Person;
import com.fitforge.domain.workouts.Workout;
import com.fitforge.domain.workouts.WorkoutAssignment;
import com.fitforge.exceptions.NotFoundException;
import com.fitforge.persistence.interfaces.AssignmentQuery;
import com.fitforge.persistence.interfaces.PersonRepository;
import com.fitforge.persistence.interfaces.WorkoutAssignmentRepository;
import com.fitforge.persistence.interfaces.WorkoutRepository;
import com.fitforge.persistence.readmodel.AssignmentSummary;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class WorkoutAssignmentServiceImpl implements WorkoutAssignmentService {

    private final WorkoutAssignmentRepository workoutAssignmentRepository;
    private final WorkoutRepository workoutRepository;
    private final PersonRepository personRepository;
    private final AssignmentQuery assignmentQuery;

    @Override
    public WorkoutAssignment assign(Long coachId, CreateAssignmentRequest request) {
        Person coach = personRepository.findById(coachId)
                .orElseThrow(() -> new NotFoundException("Coach", coachId));

        Person client = personRepository.findById(request.clientId())
                .orElseThrow(() -> new NotFoundException("Individual user", request.clientId()));

        Workout workout = workoutRepository.findById(request.workoutId())
                .orElseThrow(() -> new NotFoundException("Workout", request.workoutId()));

        WorkoutAssignment assignment =
                new WorkoutAssignment(workout, client, coach, request.dueDate());

        return workoutAssignmentRepository.save(assignment);
    }

    @Override
    @Transactional(readOnly = true)
    public WorkoutAssignment getById(Long id) {
        return find(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkoutAssignment> getByClient(Long clientId) {
        return workoutAssignmentRepository.findByClientId(clientId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkoutAssignment> getActiveByClient(Long clientId) {
        return workoutAssignmentRepository.findActiveByClientId(clientId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkoutAssignment> getByCoach(Long coachId) {
        return workoutAssignmentRepository.findByAssignedById(coachId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssignmentSummary> getOverdue() {
        return assignmentQuery.findOverdue(LocalDate.now());
    }

    @Override
    public WorkoutAssignment reschedule(Long id, UpdateAssignmentRequest request) {
        WorkoutAssignment assignment = find(id);

        if (request.dueDate() != null) {
            assignment.setDueDate(request.dueDate());
        }

        return workoutAssignmentRepository.save(assignment);
    }

    @Override
    public WorkoutAssignment complete(Long id) {
        WorkoutAssignment assignment = find(id);
        assignment.markCompleted();
        return workoutAssignmentRepository.save(assignment);
    }

    @Override
    public void delete(Long id) {
        if (!workoutAssignmentRepository.existsById(id)) {
            throw new NotFoundException("Workout assignment", id);
        }
        workoutAssignmentRepository.deleteById(id);
    }

    private WorkoutAssignment find(Long id) {
        return workoutAssignmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Workout assignment", id));
    }
}
