package com.fitforge.persistence.interfaces;

import com.fitforge.domain.workouts.Workout;

import java.util.List;
import java.util.Optional;

/**
 * The business layer's view of workout storage.
 *
 * <p>Deliberately expressed in domain types only, and deliberately not derived from any
 * persistence framework: the implementation lives in the persistence layer, so the dependency
 * points inwards. Only the operations the application actually needs appear here.
 */
public interface WorkoutRepository {

    /**
     * Stores the workout and returns it as it now stands.
     *
     * <p>A workout without an id is inserted; one with an id is updated in place, which keeps
     * the rows of any exercise that survived the change.
     */
    Workout save(Workout workout);

    Optional<Workout> findById(Long id);

    List<Workout> findByAuthorId(Long authorId);

    boolean existsById(Long id);

    void deleteById(Long id);
}
