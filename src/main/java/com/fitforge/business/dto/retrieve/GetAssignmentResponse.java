package com.fitforge.business.dto.retrieve;

import java.time.LocalDate;

public record GetAssignmentResponse(
        Long id,
        GetWorkoutResponse workout,
        PersonResponse client,
        PersonResponse assignedBy,
        LocalDate assignedOn,
        LocalDate dueDate,
        boolean completed,
        boolean overdue
) {}
