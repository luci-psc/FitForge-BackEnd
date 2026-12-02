package com.fitforge.persistence.interfaces;

import com.fitforge.domain.workouts.Workout;

import java.util.List;
import java.util.Optional;

public interface WorkoutRepository {

    Workout save(Workout workout);

    Optional<Workout> findById(Long id);

    List<Workout> findByAuthorId(Long authorId);

    boolean existsById(Long id);

    void deleteById(Long id);
}
