package com.fitforge.business.mapper;

import com.fitforge.business.dto.create.CreateExerciseRequest;
import com.fitforge.business.dto.retrieve.GetExerciseResponse;
import com.fitforge.business.dto.retrieve.GetWorkoutResponse;
import com.fitforge.business.dto.retrieve.PersonResponse;
import com.fitforge.domain.people.Person;
import com.fitforge.domain.workouts.Exercise;
import com.fitforge.domain.workouts.Workout;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class WorkoutDtoMapper {

    public Exercise toDomain(CreateExerciseRequest request) {
        if (request == null) {
            return null;
        }
        return new Exercise(
                request.name(),
                request.sets(),
                request.reps(),
                request.weight(),
                request.description(),
                request.muscleGroup()
        );
    }

    public List<Exercise> toDomain(List<CreateExerciseRequest> requests) {
        if (requests == null) {
            return null;
        }
        return requests.stream()
                .map(this::toDomain)
                .toList();
    }

    public GetWorkoutResponse toResponse(Workout workout) {
        if (workout == null) {
            return null;
        }
        return new GetWorkoutResponse(
                workout.getId(),
                workout.getName(),
                workout.getDescription(),
                workout.getExercises().stream()
                        .map(this::toResponse)
                        .toList(),
                workout.getBodyRegion(),
                workout.getTargetedMuscleGroups(),
                toResponse(workout.getAuthor())
        );
    }

    public GetExerciseResponse toResponse(Exercise exercise) {
        if (exercise == null) {
            return null;
        }
        return new GetExerciseResponse(
                exercise.getId(),
                exercise.getSets(),
                exercise.getReps(),
                exercise.getWeight(),
                exercise.getName(),
                exercise.getDescription(),
                exercise.getMuscleGroup()
        );
    }

    public PersonResponse toResponse(Person person) {
        if (person == null) {
            return null;
        }
        return new PersonResponse(
                person.getId(),
                person.getFirstName(),
                person.getLastName(),
                person.getEmail()
        );
    }
}
