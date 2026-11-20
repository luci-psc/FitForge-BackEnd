package com.fitforge.business;

import com.fitforge.business.dto.create.CreateWorkoutRequest;
import com.fitforge.business.dto.update.UpdateWorkoutRequest;
import com.fitforge.business.interfaces.WorkoutService;
import com.fitforge.business.mapper.WorkoutDtoMapper;
import com.fitforge.domain.workouts.Workout;
import com.fitforge.exceptions.NotFoundException;
import com.fitforge.persistence.PersonEntity;
import com.fitforge.persistence.WorkoutEntity;
import com.fitforge.persistence.mapper.PersonEntityMapper;
import com.fitforge.persistence.mapper.WorkoutEntityMapper;
import com.fitforge.persistence.repository.PersonRepository;
import com.fitforge.persistence.repository.WorkoutRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class WorkoutServiceImpl implements WorkoutService {

    private final WorkoutRepository workoutRepository;
    private final PersonRepository personRepository;
    private final WorkoutEntityMapper workoutEntityMapper;
    private final PersonEntityMapper personEntityMapper;
    private final WorkoutDtoMapper workoutDtoMapper;

    @Override
    public Workout create(Long authorId, CreateWorkoutRequest request) {
        PersonEntity author = personRepository.findById(authorId)
                .orElseThrow(() -> new NotFoundException("Person", authorId));

        Workout workout = new Workout(
                request.name(),
                request.description(),
                workoutDtoMapper.toDomain(request.exercises()),
                personEntityMapper.toDomain(author)
        );

        WorkoutEntity entity = new WorkoutEntity();
        entity.setAuthor(author);
        workoutEntityMapper.updateEntity(entity, workout);

        return workoutEntityMapper.toDomain(workoutRepository.saveAndFlush(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public Workout getById(Long id) {
        return workoutEntityMapper.toDomain(findEntity(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Workout> getByAuthor(Long authorId) {
        return workoutRepository.findByAuthorId(authorId).stream()
                .map(workoutEntityMapper::toDomain)
                .toList();
    }

    @Override
    public Workout update(Long id, UpdateWorkoutRequest request) {
        WorkoutEntity entity = findEntity(id);
        Workout workout = workoutEntityMapper.toDomain(entity);

        if (request.name() != null) {
            workout.setName(request.name());
        }
        if (request.description() != null) {
            workout.setDescription(request.description());
        }
        if (request.exercises() != null) {
            workout.setExercises(workoutDtoMapper.toDomain(request.exercises()));
        }

        workoutEntityMapper.updateEntity(entity, workout);

        return workoutEntityMapper.toDomain(workoutRepository.saveAndFlush(entity));
    }

    @Override
    public void delete(Long id) {
        if (!workoutRepository.existsById(id)) {
            throw new NotFoundException("Workout", id);
        }
        workoutRepository.deleteById(id);
    }

    private WorkoutEntity findEntity(Long id) {
        return workoutRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Workout", id));
    }
}
