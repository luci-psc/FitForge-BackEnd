package com.fitforge.business.interfaces;

import com.fitforge.business.dto.create.CreateWorkoutRequest;
import com.fitforge.business.dto.update.UpdateWorkoutRequest;
import com.fitforge.domain.workouts.Workout;

import java.util.List;


public interface WorkoutService {

    Workout create(Long authorId, CreateWorkoutRequest request);

    Workout getById(Long id);

    List<Workout> getByAuthor(Long authorId);

    Workout update(Long id, UpdateWorkoutRequest request);

    void delete(Long id);
}
