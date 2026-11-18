package com.fitforge.persistence.mapper;

import com.fitforge.domain.workouts.Exercise;
import com.fitforge.persistence.ExerciseEntity;
import org.springframework.stereotype.Component;

@Component
public class ExerciseEntityMapper {

    public Exercise toDomain(ExerciseEntity entity) {
        if (entity == null) {
            return null;
        }
        return new Exercise(
                entity.getId(),
                entity.getName(),
                entity.getSets(),
                entity.getReps(),
                entity.getWeight(),
                entity.getDescription(),
                entity.getMuscleGroup()
        );
    }

    /**
     * Copies an exercise onto its row. The id is deliberately left alone: it
     * belongs to the row, not to the exercise being written onto it.
     */
    public void updateEntity(ExerciseEntity entity, Exercise exercise) {
        entity.setName(exercise.getName());
        entity.setDescription(exercise.getDescription());
        entity.setSets(exercise.getSets());
        entity.setReps(exercise.getReps());
        entity.setWeight(exercise.getWeight());
        entity.setMuscleGroup(exercise.getMuscleGroup());
    }
}
