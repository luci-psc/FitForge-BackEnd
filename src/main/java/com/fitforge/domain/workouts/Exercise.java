package com.fitforge.domain.workouts;

import com.fitforge.enums.MuscleGroup;
import lombok.Getter;

@Getter
public class Exercise {
    private final Long id;
    private String name;
    private int sets;
    private int reps;
    private float weight;
    private String description;
    private MuscleGroup muscleGroup;

    public Exercise(String name, int sets, int reps, float weight, String description, MuscleGroup muscleGroup) {
        this(null, name, sets, reps, weight, description, muscleGroup);
    }

    /**
     * Rebuilds an exercise that already exists in storage. The id is assigned
     * once, at construction, and never changes.
     */
    public Exercise(Long id, String name, int sets, int reps, float weight, String description, MuscleGroup muscleGroup) {
        this.id = id;
        setName(name);
        setSets(sets);
        setReps(reps);
        setWeight(weight);
        setDescription(description);
        setMuscleGroup(muscleGroup);
    }

    public void setName(String name) {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException();
        }
        this.name = name;
    }

    public void setSets(int sets) {
        if (sets < 1 || sets > 20) {
            throw new IllegalArgumentException("sets must be between 1 and 20");
        }
        this.sets = sets;
    }

    public void setReps(int reps) {
        if (reps < 1 || reps > 100) {
            throw new IllegalArgumentException("reps must be between 1 and 100");
        }
        this.reps = reps;
    }

    public void setWeight(float weight) {
        if (weight < 0 || weight > 400) {
            throw new IllegalArgumentException("weight must be between 0 and 400");
        }
        this.weight = weight;
    }

    public void setDescription(String description) {
        if (description == null || description.isEmpty()) {
            throw new IllegalArgumentException("description must not be empty");
        }
        this.description = description;
    }

    public void setMuscleGroup(MuscleGroup muscleGroup) {
        if (muscleGroup == null) {
            throw new IllegalArgumentException("muscleGroup must not be null");
        }
        this.muscleGroup = muscleGroup;
    }
}
