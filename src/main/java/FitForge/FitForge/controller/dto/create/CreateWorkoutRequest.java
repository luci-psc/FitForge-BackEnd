package FitForge.FitForge.controller.dto.create;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateWorkoutRequest (
    @NotBlank(message = "Title cannot be left blank")
    @Size(max = 100, message = "Workout name must be 100 characters at most")
    String name,

    @NotBlank(message = "Description cannot be left blank")
    @Size(max = 500, message = "Workout description must be 500 characters at most")
    String description,

    @NotEmpty(message = "A workout must contain at least one exercise")
    @Valid
    List<CreateExerciseRequest> exercises
) {}
