package FitForge.FitForge.controller.dto;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
public class GetExerciseResponse {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "sets is required")
    @Min(value = 1, message = "sets must be between 1 and 20")
    @Max(value = 20, message = "sets must be between 1 and 20")
    private Integer sets;

    @NotNull(message = "reps is required")
    @Min(value = 1, message = "reps must be between 1 and 100")
    @Max(value = 100, message = "reps must be between 1 and 100")
    private Integer reps;

    @NotNull(message = "weight is required")
    @PositiveOrZero(message = "weight cannot be negative")
    @DecimalMax(value = "400.0", message = "weight must be at most 400")
    private Float weight;
}
