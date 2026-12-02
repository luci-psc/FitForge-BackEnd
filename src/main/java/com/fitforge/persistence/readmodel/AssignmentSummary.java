package com.fitforge.persistence.readmodel;

import java.time.LocalDate;

public record AssignmentSummary(
        Long id,
        Long workoutId,
        String workoutName,
        String clientName,
        String coachName,
        LocalDate assignedOn,
        LocalDate dueDate,
        Integer daysOverdue
) {}
