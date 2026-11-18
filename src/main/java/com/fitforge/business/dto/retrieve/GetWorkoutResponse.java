package com.fitforge.business.dto.retrieve;
import com.fitforge.enums.Body;
import com.fitforge.enums.MuscleGroup;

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
