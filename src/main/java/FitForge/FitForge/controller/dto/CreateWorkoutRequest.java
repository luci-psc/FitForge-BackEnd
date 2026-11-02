package FitForge.FitForge.controller.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class CreateWorkoutRequest {
    @NotBlank(message = "Title cannot be left blank")
    @Size(max = 100, message = "Workout name must be 100 characters at most")
    private String name;

    @NotBlank(message = "Description cannot be left blank")
    @Size(max = 500, message = "Workout description must be 500 characters at most")
    private String description;

    @NotEmpty(message = "A workout must contain at least one exercise")
    @Valid
    private List<CreateWorkoutExerciseRequest> exercises;
}
