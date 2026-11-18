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

/**
 * Hand-written rather than generated: {@link Workout} takes its id through a
 * constructor, its muscle groups and body region are derived getters with no
 * matching setter, and the exercise list needs reconciling child by child so
 * that {@code orphanRemoval} deletes exactly the rows that were dropped.
 */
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

    /**
     * Copies a workout onto its row. The author is deliberately left alone: it
     * is set once, when the workout is first created, from the already-loaded
     * person row.
     */
    public void updateEntity(WorkoutEntity entity, Workout workout) {
        entity.setName(workout.getName());
        entity.setDescription(workout.getDescription());
        reconcileExercises(entity, workout);
    }

    /**
     * Reuses the existing child row for every exercise that still has an id, so
     * an update rewrites those rows instead of deleting and re-inserting them.
     */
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
