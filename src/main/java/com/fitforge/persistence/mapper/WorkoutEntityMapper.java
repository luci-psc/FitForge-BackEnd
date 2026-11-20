package com.fitforge.persistence.mapper;

import com.fitforge.domain.workouts.Exercise;
import com.fitforge.domain.workouts.Workout;
import com.fitforge.persistence.ExerciseEntity;
import com.fitforge.persistence.WorkoutEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class WorkoutEntityMapper {

    private final PersonEntityMapper personEntityMapper;
    private final ExerciseEntityMapper exerciseEntityMapper;

    public Workout toDomain(WorkoutEntity entity) {
        if (entity == null) {
            return null;
        }

        List<Exercise> exercises = entity.getExercises().stream()
                .map(exerciseEntityMapper::toDomain)
                .toList();

        return new Workout(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                exercises,
                personEntityMapper.toDomain(entity.getAuthor())
        );
    }

    public void updateEntity(WorkoutEntity entity, Workout workout) {
        entity.setName(workout.getName());
        entity.setDescription(workout.getDescription());
        reconcileExercises(entity, workout);
    }

    private void reconcileExercises(WorkoutEntity entity, Workout workout) {
        Map<Long, ExerciseEntity> existingById = entity.getExercises().stream()
                .filter(child -> child.getId() != null)
                .collect(Collectors.toMap(ExerciseEntity::getId, child -> child));

        List<ExerciseEntity> rebuilt = new ArrayList<>();
        for (Exercise exercise : workout.getExercises()) {
            ExerciseEntity child = exercise.getId() == null
                    ? new ExerciseEntity()
                    : existingById.getOrDefault(exercise.getId(), new ExerciseEntity());
            exerciseEntityMapper.updateEntity(child, exercise);
            rebuilt.add(child);
        }

        entity.getExercises().clear();
        entity.getExercises().addAll(rebuilt);
    }
}
