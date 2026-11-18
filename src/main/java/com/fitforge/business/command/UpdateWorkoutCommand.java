package com.fitforge.business.command;

import com.fitforge.domain.workouts.Exercise;

import java.util.List;

public record UpdateWorkoutCommand(
        String name,
        String description,
        List<Exercise> exercises
) {}