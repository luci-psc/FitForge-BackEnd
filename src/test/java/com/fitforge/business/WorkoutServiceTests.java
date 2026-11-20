package com.fitforge.business;

import com.fitforge.business.dto.create.CreateExerciseRequest;
import com.fitforge.business.dto.create.CreateWorkoutRequest;
import com.fitforge.business.dto.update.UpdateWorkoutRequest;
import com.fitforge.business.mapper.WorkoutDtoMapper;
import com.fitforge.domain.workouts.Exercise;
import com.fitforge.domain.workouts.Workout;
import com.fitforge.enums.MuscleGroup;
import com.fitforge.exceptions.NotFoundException;
import com.fitforge.persistence.ExerciseEntity;
import com.fitforge.persistence.PersonEntity;
import com.fitforge.persistence.WorkoutEntity;
import com.fitforge.persistence.mapper.ExerciseEntityMapper;
import com.fitforge.persistence.mapper.PersonEntityMapper;
import com.fitforge.persistence.mapper.WorkoutEntityMapper;
import com.fitforge.persistence.repository.PersonRepository;
import com.fitforge.persistence.repository.WorkoutRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * The repositories are mocked; the mappers are the real ones, since they are
 * pure functions and stubbing them would only assert that the stubs were called.
 */
@ExtendWith(MockitoExtension.class)
class WorkoutServiceTests {

    @Mock private WorkoutRepository workoutRepository;
    @Mock private PersonRepository personRepository;

    private WorkoutServiceImpl workoutServiceImpl;

    private PersonEntity authorRow;

    @BeforeEach
    void setUp() {
        PersonEntityMapper personEntityMapper = new PersonEntityMapper();
        WorkoutEntityMapper workoutEntityMapper =
                new WorkoutEntityMapper(personEntityMapper, new ExerciseEntityMapper());

        workoutServiceImpl = new WorkoutServiceImpl(
                workoutRepository, personRepository, workoutEntityMapper, personEntityMapper,
                new WorkoutDtoMapper());

        authorRow = personRow();
    }

    private PersonEntity personRow() {
        PersonEntity person = new PersonEntity();
        person.setId(1L);
        person.setFirstName("Ada");
        person.setLastName("Lovelace");
        person.setEmail("ada@example.com");
        person.setPassword("password1");
        return person;
    }

    private ExerciseEntity curlRow() {
        ExerciseEntity exercise = new ExerciseEntity();
        exercise.setId(7L);
        exercise.setName("Bicep Curl");
        exercise.setDescription("Curl the bar");
        exercise.setSets(3);
        exercise.setReps(10);
        exercise.setWeight(20f);
        exercise.setMuscleGroup(MuscleGroup.BICEPS);
        return exercise;
    }

    /** A workout as it comes back from the database: ids on the row and its children. */
    private WorkoutEntity storedRow() {
        WorkoutEntity workout = new WorkoutEntity();
        workout.setId(5L);
        workout.setName("Arm Day");
        workout.setDescription("Mostly arms");
        workout.setAuthor(authorRow);
        workout.getExercises().add(curlRow());
        return workout;
    }

    private CreateExerciseRequest curlRequest() {
        return new CreateExerciseRequest(3, 10, 20f, "Bicep Curl", "Curl the bar", MuscleGroup.BICEPS);
    }

    private CreateExerciseRequest squatRequest() {
        return new CreateExerciseRequest(4, 8, 80f, "Squat", "Sit down, stand up", MuscleGroup.LEGS);
    }

    // Makes saveAndFlush() behave like a store that returns what it was given.
    private void saveReturnsItsArgument() {
        when(workoutRepository.saveAndFlush(any())).thenAnswer(call -> call.getArgument(0));
    }

    private WorkoutEntity captureSavedRow() {
        ArgumentCaptor<WorkoutEntity> saved = ArgumentCaptor.forClass(WorkoutEntity.class);
        verify(workoutRepository).saveAndFlush(saved.capture());
        return saved.getValue();
    }

    @Test
    void createBuildsAWorkoutForTheAuthorAndSavesIt() {
        when(personRepository.findById(1L)).thenReturn(Optional.of(authorRow));
        saveReturnsItsArgument();

        Workout result = workoutServiceImpl.create(
                1L, new CreateWorkoutRequest("Arm Day", "Mostly arms", List.of(curlRequest())));

        WorkoutEntity saved = captureSavedRow();
        assertThat(saved.getName()).isEqualTo("Arm Day");
        assertThat(saved.getDescription()).isEqualTo("Mostly arms");
        assertThat(saved.getAuthor())
                .as("the author is the row that was loaded, not a fresh one")
                .isSameAs(authorRow);
        assertThat(saved.getExercises())
                .extracting(ExerciseEntity::getName)
                .containsExactly("Bicep Curl");

        assertThat(result.getName()).isEqualTo("Arm Day");
        assertThat(result.getAuthor().getEmail()).isEqualTo("ada@example.com");
    }

    @Test
    void createLeavesTheIdsToTheDatabase() {
        when(personRepository.findById(1L)).thenReturn(Optional.of(authorRow));
        saveReturnsItsArgument();

        workoutServiceImpl.create(
                1L, new CreateWorkoutRequest("Arm Day", "Mostly arms", List.of(curlRequest())));

        WorkoutEntity saved = captureSavedRow();
        assertThat(saved.getId()).isNull();
        assertThat(saved.getExercises())
                .extracting(ExerciseEntity::getId)
                .containsOnlyNulls();
    }

    @Test
    void createFailsWhenTheAuthorDoesNotExist() {
        when(personRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> workoutServiceImpl.create(
                99L, new CreateWorkoutRequest("Arm Day", "Mostly arms", List.of(curlRequest()))))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Person with id 99");

        verifyNoInteractions(workoutRepository);
    }

    @Test
    void createRejectsAnInvalidWorkoutBeforeSaving() {
        when(personRepository.findById(1L)).thenReturn(Optional.of(authorRow));

        assertThatThrownBy(() -> workoutServiceImpl.create(
                1L, new CreateWorkoutRequest("", "Mostly arms", List.of(curlRequest()))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Workout name cannot be empty");

        verifyNoInteractions(workoutRepository);
    }

    @Test
    void getByIdReturnsTheWorkout() {
        when(workoutRepository.findById(5L)).thenReturn(Optional.of(storedRow()));

        Workout result = workoutServiceImpl.getById(5L);

        assertThat(result.getId()).isEqualTo(5L);
        assertThat(result.getName()).isEqualTo("Arm Day");
        assertThat(result.getAuthor().getId()).isEqualTo(1L);
        assertThat(result.getExercises())
                .extracting(Exercise::getId)
                .containsExactly(7L);
    }

    @Test
    void getByIdFailsWhenMissing() {
        when(workoutRepository.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> workoutServiceImpl.getById(5L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Workout with id 5");
    }

    @Test
    void getByAuthorDelegatesToTheRepository() {
        when(workoutRepository.findByAuthorId(1L)).thenReturn(List.of(storedRow()));

        assertThat(workoutServiceImpl.getByAuthor(1L))
                .extracting(Workout::getName)
                .containsExactly("Arm Day");
    }

    @Test
    void updateChangesOnlyTheFieldsThatWereSupplied() {
        when(workoutRepository.findById(5L)).thenReturn(Optional.of(storedRow()));
        saveReturnsItsArgument();

        Workout result = workoutServiceImpl.update(5L, new UpdateWorkoutRequest("Arm Day v2", null, null));

        assertThat(result.getId()).isEqualTo(5L);
        assertThat(result.getName()).isEqualTo("Arm Day v2");
        assertThat(result.getDescription()).isEqualTo("Mostly arms");
        assertThat(result.getExercises()).hasSize(1);
    }

    @Test
    void updateKeepsTheExistingExerciseRows() {
        when(workoutRepository.findById(5L)).thenReturn(Optional.of(storedRow()));
        saveReturnsItsArgument();

        workoutServiceImpl.update(5L, new UpdateWorkoutRequest("Arm Day v2", null, null));

        assertThat(captureSavedRow().getExercises())
                .as("an untouched exercise keeps its row, so orphanRemoval deletes nothing")
                .extracting(ExerciseEntity::getId)
                .containsExactly(7L);
    }

    @Test
    void updateReplacesTheExerciseListWhenOneIsGiven() {
        when(workoutRepository.findById(5L)).thenReturn(Optional.of(storedRow()));
        saveReturnsItsArgument();

        Workout result = workoutServiceImpl.update(5L, new UpdateWorkoutRequest(null, null, List.of(squatRequest())));

        assertThat(result.getName()).isEqualTo("Arm Day");
        assertThat(result.getExercises())
                .extracting(Exercise::getName)
                .containsExactly("Squat");
        assertThat(captureSavedRow().getExercises())
                .as("the replacement is a new row; the old one is left for orphanRemoval")
                .extracting(ExerciseEntity::getId)
                .containsOnlyNulls();
    }

    @Test
    void updateRejectsAnInvalidValueBeforeSaving() {
        when(workoutRepository.findById(5L)).thenReturn(Optional.of(storedRow()));

        assertThatThrownBy(() -> workoutServiceImpl.update(5L, new UpdateWorkoutRequest("", null, null)))
                .isInstanceOf(IllegalArgumentException.class);

        verify(workoutRepository, never()).saveAndFlush(any());
    }

    @Test
    void updateFailsWhenTheWorkoutIsMissing() {
        when(workoutRepository.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> workoutServiceImpl.update(5L, new UpdateWorkoutRequest("Arm Day v2", null, null)))
                .isInstanceOf(NotFoundException.class);

        verify(workoutRepository, never()).saveAndFlush(any());
    }

    @Test
    void deleteRemovesAnExistingWorkout() {
        when(workoutRepository.existsById(5L)).thenReturn(true);

        workoutServiceImpl.delete(5L);

        verify(workoutRepository).deleteById(5L);
    }

    @Test
    void deleteFailsWhenTheWorkoutIsMissing() {
        when(workoutRepository.existsById(5L)).thenReturn(false);

        assertThatThrownBy(() -> workoutServiceImpl.delete(5L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Workout with id 5");

        verify(workoutRepository, never()).deleteById(anyLong());
    }
}
