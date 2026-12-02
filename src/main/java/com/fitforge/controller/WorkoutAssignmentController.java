package com.fitforge.controller;

import com.fitforge.business.WorkoutAssignmentService;
import com.fitforge.business.dto.create.CreateAssignmentRequest;
import com.fitforge.business.dto.retrieve.GetAssignmentResponse;
import com.fitforge.business.dto.update.UpdateAssignmentRequest;
import com.fitforge.business.mapper.AssignmentDtoMapper;
import com.fitforge.domain.workouts.WorkoutAssignment;
import com.fitforge.persistence.readmodel.AssignmentSummary;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/assignments")
@RequiredArgsConstructor
public class WorkoutAssignmentController {

    private final WorkoutAssignmentService workoutAssignmentService;
    private final AssignmentDtoMapper assignmentDtoMapper;

    @PostMapping
    public ResponseEntity<GetAssignmentResponse> assign(
            @Valid @RequestBody CreateAssignmentRequest request,
            @RequestParam Long coachId
    ) {
        WorkoutAssignment created = workoutAssignmentService.assign(coachId, request);

        return ResponseEntity
                .created(URI.create("/assignments/" + created.getId()))
                .body(assignmentDtoMapper.toResponse(created));
    }

    @GetMapping("/{id}")
    public GetAssignmentResponse getById(@PathVariable Long id) {
        return assignmentDtoMapper.toResponse(workoutAssignmentService.getById(id));
    }

    @GetMapping
    public List<GetAssignmentResponse> getByClient(
            @RequestParam Long clientId,
            @RequestParam(defaultValue = "false") boolean activeOnly
    ) {
        List<WorkoutAssignment> assignments = activeOnly
                ? workoutAssignmentService.getActiveByClient(clientId)
                : workoutAssignmentService.getByClient(clientId);

        return toResponses(assignments);
    }

    @GetMapping("/assigned-by")
    public List<GetAssignmentResponse> getByCoach(@RequestParam Long coachId) {
        return toResponses(workoutAssignmentService.getByCoach(coachId));
    }

    @GetMapping("/overdue")
    public List<AssignmentSummary> getOverdue() {
        return workoutAssignmentService.getOverdue();
    }

    @PatchMapping("/{id}")
    public GetAssignmentResponse reschedule(
            @PathVariable Long id,
            @Valid @RequestBody UpdateAssignmentRequest request
    ) {
        return assignmentDtoMapper.toResponse(workoutAssignmentService.reschedule(id, request));
    }

    @PostMapping("/{id}/completion")
    public GetAssignmentResponse complete(@PathVariable Long id) {
        return assignmentDtoMapper.toResponse(workoutAssignmentService.complete(id));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        workoutAssignmentService.delete(id);
    }

    private List<GetAssignmentResponse> toResponses(List<WorkoutAssignment> assignments) {
        return assignments.stream()
                .map(assignmentDtoMapper::toResponse)
                .toList();
    }
}
