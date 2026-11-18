package com.fitforge.controller;

import com.fitforge.business.dto.create.CreateWorkoutRequest;
import com.fitforge.business.dto.retrieve.GetWorkoutResponse;
import com.fitforge.business.dto.update.UpdateWorkoutRequest;
import com.fitforge.business.interfaces.WorkoutService;
import com.fitforge.business.mapper.WorkoutDtoMapper;
import com.fitforge.domain.workouts.Workout;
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
@RequestMapping("/workouts")
@RequiredArgsConstructor
public class WorkoutController {

    private final WorkoutService workoutService;
    private final WorkoutDtoMapper workoutDtoMapper;

    @PostMapping
    public ResponseEntity<GetWorkoutResponse> create(
            @Valid @RequestBody CreateWorkoutRequest request,
            @RequestParam Long authorId
    ) {
        Workout created = workoutService.create(workoutDtoMapper.toCommand(request, authorId));

        return ResponseEntity
                .created(URI.create("/workouts/" + created.getId()))
                .body(workoutDtoMapper.toResponse(created));
    }

    @GetMapping("/{id}")
    public GetWorkoutResponse getById(@PathVariable Long id) {
        return workoutDtoMapper.toResponse(workoutService.getById(id));
    }

    @GetMapping
    public List<GetWorkoutResponse> getByAuthor(@RequestParam Long authorId) {
        return workoutService.getByAuthor(authorId).stream()
                .map(workoutDtoMapper::toResponse)
                .toList();
    }

    @PatchMapping("/{id}")
    public GetWorkoutResponse update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateWorkoutRequest request
    ) {
        Workout updated = workoutService.update(id, workoutDtoMapper.toCommand(request));
        return workoutDtoMapper.toResponse(updated);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        workoutService.delete(id);
    }
}