package com.fitforge.business.interfaces;

import com.fitforge.business.command.CreateWorkoutCommand;
import com.fitforge.business.command.UpdateWorkoutCommand;
import com.fitforge.domain.workouts.Workout;

import java.util.List;

/**
 * The workout use cases offered to the presentation layer.
 */
public interface WorkoutService {

    Workout create(CreateWorkoutCommand command);

    Workout getById(Long id);

    List<Workout> getByAuthor(Long authorId);

    Workout update(Long id, UpdateWorkoutCommand command);

    void delete(Long id);
}
