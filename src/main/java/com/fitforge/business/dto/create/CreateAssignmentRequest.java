package com.fitforge.business.dto.create;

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

        //Mark/Marc   Jonkers
        //GDPR
        //if GDPR is fully implemented, it could be considered lvl 3
        //what are some mandatory implementations
        //make a plan for what you need for every grade (Analysis, Design ...) in order for it to be Lvl 3
) {}
