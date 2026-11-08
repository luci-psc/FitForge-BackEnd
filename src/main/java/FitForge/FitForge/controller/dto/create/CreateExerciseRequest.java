package FitForge.FitForge.controller.dto.create;

import FitForge.FitForge.enums.MuscleGroup;
import jakarta.validation.constraints.*;

public record CreateExerciseRequest (
    @NotNull(message = "sets is required")
    @Min(value = 1, message = "sets must be between 1 and 20")
    @Max(value = 20, message = "sets must be between 1 and 20")
    Integer sets,

    @NotNull(message = "reps is required")
    @Min(value = 1, message = "reps must be between 1 and 100")
    @Max(value = 100, message = "reps must be between 1 and 100")
    Integer reps,

    @NotNull(message = "weight is required")
    @PositiveOrZero(message = "weight cannot be negative")
    @DecimalMax(value = "400.0", message = "weight must be at most 400")
    Float weight,

    @NotBlank(message = "name is required")
    @Size(max = 100, message = "name must be 100 characters at most")
    String name,

    @NotBlank(message = "description is required")
    @Size(max = 500, message = "description must be 500 characters at most")
    String description,

    @NotNull(message = "muscleGroup is required")
    MuscleGroup muscleGroup
) {}
