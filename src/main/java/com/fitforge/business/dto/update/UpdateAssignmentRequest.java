package com.fitforge.business.dto.update;

import jakarta.validation.constraints.FutureOrPresent;

import java.time.LocalDate;

public record UpdateAssignmentRequest(
    @FutureOrPresent(message = "Due date cannot be in the past")
    LocalDate dueDate
) {}
