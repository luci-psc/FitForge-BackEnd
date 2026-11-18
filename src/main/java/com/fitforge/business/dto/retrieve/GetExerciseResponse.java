package com.fitforge.business.dto.retrieve;
import com.fitforge.enums.MuscleGroup;

public record GetExerciseResponse (
     Long id,
     Integer sets,
     Integer reps,
     Float weight,
     String name,
     String description,
     MuscleGroup muscleGroup
) {}
