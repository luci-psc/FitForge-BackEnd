package com.fitforge.domain.workouts;

import com.fitforge.domain.people.Person;
import com.fitforge.enums.Body;
import com.fitforge.enums.MuscleGroup;
import lombok.Getter;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Collections;
import java.util.List;
import java.util.Set;

@Getter
public class Workout {
    private final Long id;
    private String name;
    private String description;
    private List<Exercise> exercises;

    private Person author;

    public Workout(String name, String description, List<Exercise> exercises, Person author) {
        this(null, name, description, exercises, author);
    }

    /**
     * Rebuilds a workout that already exists in storage. The id is assigned
     * once, at construction, and never changes.
     */
    public Workout(Long id, String name, String description, List<Exercise> exercises, Person author) {
        this.id = id;
        setName(name);
        setDescription(description);
        setExercises(exercises);
        setAuthor(author);
    }

    public void setName(String name) {
        if(name == null || name.isEmpty()){
            throw new IllegalArgumentException("Workout name cannot be empty");
        }
        this.name = name;
    }

    public void setDescription(String description) {
        if(description == null || description.isEmpty()){
            throw new IllegalArgumentException("Workout description cannot be empty");
        }
        this.description = description;
    }

    public List<Exercise> getExercises() {
        return Collections.unmodifiableList(exercises);
    }

    public void setExercises(List<Exercise> exercises) {
        if(exercises == null || exercises.isEmpty()){
            throw new IllegalArgumentException("Workout exercises cannot be empty");
        }
        this.exercises = new ArrayList<>(exercises);
    }

    public void addExercise(Exercise exercise) {
        if (exercise == null) {
            throw new IllegalArgumentException("Exercise must not be null");
        }
        this.exercises.add(exercise);
    }

    public void removeExercise(Exercise exercise) {
        if (exercises.size() <= 1) {
            throw new IllegalArgumentException("Workout must keep at least one exercise");
        }
        this.exercises.remove(exercise);
    }

    public void setAuthor(Person author) {
        if (author == null) {
            throw new IllegalArgumentException("Workout must have an author");
        }
        this.author = author;
    }

    public Set<MuscleGroup> getTargetedMuscleGroups() {
        Set<MuscleGroup> targeted = EnumSet.noneOf(MuscleGroup.class);
        for (Exercise exercise : exercises) {
            targeted.add(exercise.getMuscleGroup());
        }
        return Collections.unmodifiableSet(targeted);
    }

    public Body getBodyRegion() {
        Set<Body> regions = EnumSet.noneOf(Body.class);
        for (MuscleGroup muscleGroup : getTargetedMuscleGroups()) {
            if (muscleGroup.getRegion() != Body.CORE) {
                regions.add(muscleGroup.getRegion());
            }
        }
        if (regions.isEmpty()) {
            return Body.CORE;
        }
        if (regions.size() == 1) {
            return regions.iterator().next();
        }
        return Body.FULL_BODY;
    }
}
