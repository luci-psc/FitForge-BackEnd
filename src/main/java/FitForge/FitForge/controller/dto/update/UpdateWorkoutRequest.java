package FitForge.FitForge.controller.dto.update;

import FitForge.FitForge.controller.dto.create.CreateExerciseRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record UpdateWorkoutRequest (
    @Size(min = 1, max = 100, message = "Workout name must between 1 and 100 characters at most")
    String name,

    @Size(min = 1, max = 500, message = "Workout description must be between 1 and 500 characters at most")
    String description,

    @Size(min = 1, message = "A workout must contain at least one exercise")
    @Valid
    List<CreateExerciseRequest> exercises
) {}
