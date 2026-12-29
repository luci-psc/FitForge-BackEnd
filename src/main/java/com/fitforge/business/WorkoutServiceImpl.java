package com.fitforge.business;

import com.fitforge.business.dto.create.CreateWorkoutRequest;
import com.fitforge.business.dto.update.UpdateWorkoutRequest;
import com.fitforge.persistence.interfaces.PersonRepository;
import com.fitforge.persistence.interfaces.WorkoutAssignmentRepository;
import com.fitforge.persistence.interfaces.WorkoutRepository;
import com.fitforge.business.mapper.WorkoutDtoMapper;
import com.fitforge.domain.people.Person;
import com.fitforge.domain.workouts.Workout;
import com.fitforge.exceptions.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class WorkoutServiceImpl implements WorkoutService {

    private final WorkoutRepository workoutRepository;
    private final WorkoutAssignmentRepository workoutAssignmentRepository;
    private final PersonRepository personRepository;
    private final WorkoutDtoMapper workoutDtoMapper;

    @Override
    public Workout create(Long authorId, CreateWorkoutRequest request) {
        Person author = personRepository.findById(authorId)
                .orElseThrow(() -> new NotFoundException("Person", authorId));

        Workout workout = new Workout(
                request.name(),
                request.description(),
                workoutDtoMapper.toDomain(request.exercises()),
                author
        );

        return workoutRepository.save(workout);
    }

    @Override
    @Transactional(readOnly = true)
    public Workout getById(Long id) {
        return find(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Workout> getByAuthor(Long authorId) {
        return workoutRepository.findByAuthorId(authorId);
    }

    @Override
    public Workout update(Long id, UpdateWorkoutRequest request) {
        Workout workout = find(id);

        if (request.name() != null) {
            workout.setName(request.name());
        }
        if (request.description() != null) {
            workout.setDescription(request.description());
        }
        if (request.exercises() != null) {
            workout.setExercises(workoutDtoMapper.toDomain(request.exercises()));
        }

        return workoutRepository.save(workout);
    }

    @Override
    public void delete(Long id) {
        if (!workoutRepository.existsById(id)) {
            throw new NotFoundException("Workout", id);
        }
        // The assignment table references the workout without ON DELETE CASCADE, so deleting
        // an assigned workout would fail in the database. Refuse it up front (409 Conflict).
        if (workoutAssignmentRepository.existsByWorkoutId(id)) {
            throw new IllegalStateException(
                    "Workout " + id + " is still assigned. Remove its assignments, completed ones included, first.");
        }
        workoutRepository.deleteById(id);
    }

    private Workout find(Long id) {
        return workoutRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Workout", id));
    }
}
