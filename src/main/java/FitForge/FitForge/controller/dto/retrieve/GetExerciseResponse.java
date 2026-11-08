package FitForge.FitForge.controller.dto.retrieve;
import FitForge.FitForge.enums.MuscleGroup;

public record GetExerciseResponse (
     Long id,
     Integer sets,
     Integer reps,
     Float weight,
     String name,
     String description,
     MuscleGroup muscleGroup
) {}
