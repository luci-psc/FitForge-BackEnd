package FitForge.FitForge.controller.dto.create;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CreateAssignmentRequest (
        @NotNull(message = "workoutId is required")
        Long workoutId,

        @NotNull(message = "clientId is required")
        Long clientId,

        @FutureOrPresent(message = "Due date cannot be in the past")
        LocalDate dueDate

) {}
