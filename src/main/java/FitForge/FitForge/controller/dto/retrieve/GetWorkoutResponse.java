package FitForge.FitForge.controller.dto.retrieve;
import FitForge.FitForge.enums.Body;
import FitForge.FitForge.enums.MuscleGroup;

import java.util.List;
import java.util.Set;

public record GetWorkoutResponse (
    Long id,
    String name,
    String description,
    List<GetExerciseResponse> exercises,
    Body bodyRegion,
    Set<MuscleGroup> targetedMuscleGroups,
    PersonResponse author
) {}
