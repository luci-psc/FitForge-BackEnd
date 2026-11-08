package FitForge.FitForge.controller.dto.update;

import FitForge.FitForge.enums.MuscleGroup;
import jakarta.validation.constraints.*;

public record UpdateExerciseRequest (
    @Min(value = 1, message = "sets must be between 1 and 20")
    @Max(value = 20, message = "sets must be between 1 and 20")
    Integer sets,

    @Min(value = 1, message = "reps must be between 1 and 100")
    @Max(value = 100, message = "reps must be between 1 and 100")
    Integer reps,

    @PositiveOrZero(message = "weight cannot be negative")
    @DecimalMax(value = "400.0", message = "weight must be at most 400")
    Float weight,

    @Size(min = 1, max = 100, message = "name must be 1 to 100 characters")
    String name,

    @Size(min = 1, max = 500, message = "description must be 1 to 500 characters")
    String description,

    MuscleGroup muscleGroup
) {}
