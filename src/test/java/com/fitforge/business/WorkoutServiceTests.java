package com.fitforge.business;

import com.fitforge.business.dto.create.CreateExerciseRequest;
import com.fitforge.business.dto.create.CreateWorkoutRequest;
import com.fitforge.business.dto.update.UpdateWorkoutRequest;
import com.fitforge.business.mapper.WorkoutDtoMapper;
import com.fitforge.domain.people.Person;
import com.fitforge.domain.workouts.Exercise;
import com.fitforge.domain.workouts.Workout;
import com.fitforge.enums.MuscleGroup;
import com.fitforge.exceptions.NotFoundException;
import com.fitforge.persistence.interfaces.PersonRepository;
import com.fitforge.persistence.interfaces.WorkoutAssignmentRepository;
import com.fitforge.persistence.interfaces.WorkoutRepository;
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
 * The repositories are mocked; the DTO mapper is the real one, since it is a
 * pure function and stubbing it would only assert that the stub was called.
 *
 * <p>The repositories are domain-typed ({@code save(Workout)}, not
 * {@code save(WorkoutEntity)}), so these fixtures are domain objects. Entity
 * mapping is not this test's concern and is covered by
 * {@code PersistenceMappingTests} against a real database.
 */
@ExtendWith(MockitoExtension.class)
class WorkoutServiceTests {

    @Mock private WorkoutRepository workoutRepository;
    @Mock private WorkoutAssignmentRepository workoutAssignmentRepository;
    @Mock private PersonRepository personRepository;

    private WorkoutServiceImpl workoutServiceImpl;

    private Person author;

    @BeforeEach
    void setUp() {
        workoutServiceImpl = new WorkoutServiceImpl(
                workoutRepository, workoutAssignmentRepository, personRepository, new WorkoutDtoMapper());

        author = new Person(1L, "Ada", "Lovelace", "ada@example.com", "password1");
    }

    private Exercise curl() {
        return new Exercise(7L, "Bicep Curl", 3, 10, 20f, "Curl the bar", MuscleGroup.BICEPS);
    }

    /** A workout as it comes back from the database: ids on it and on its children. */
    private Workout stored() {
        return new Workout(5L, "Arm Day", "Mostly arms", List.of(curl()), author);
    }

    private CreateExerciseRequest curlRequest() {
        return new CreateExerciseRequest(3, 10, 20f, "Bicep Curl", "Curl the bar", MuscleGroup.BICEPS);
    }

    private CreateExerciseRequest squatRequest() {
        return new CreateExerciseRequest(4, 8, 80f, "Squat", "Sit down, stand up", MuscleGroup.LEGS);
    }

    // Makes save() behave like a store that returns what it was given.
    private void saveReturnsItsArgument() {
        when(workoutRepository.save(any())).thenAnswer(call -> call.getArgument(0));
    }

    private Workout captureSaved() {
        ArgumentCaptor<Workout> saved = ArgumentCaptor.forClass(Workout.class);
        verify(workoutRepository).save(saved.capture());
        return saved.getValue();
    }

    @Test
    void createBuildsAWorkoutForTheAuthorAndSavesIt() {
        when(personRepository.findById(1L)).thenReturn(Optional.of(author));
        saveReturnsItsArgument();

        Workout result = workoutServiceImpl.create(
                1L, new CreateWorkoutRequest("Arm Day", "Mostly arms", List.of(curlRequest())));

        Workout saved = captureSaved();
        assertThat(saved.getName()).isEqualTo("Arm Day");
        assertThat(saved.getDescription()).isEqualTo("Mostly arms");
        assertThat(saved.getAuthor())
                .as("the author is the person that was loaded, not a fresh one")
                .isSameAs(author);
        assertThat(saved.getExercises())
                .extracting(Exercise::getName)
                .containsExactly("Bicep Curl");

        assertThat(result.getName()).isEqualTo("Arm Day");
        assertThat(result.getAuthor().getEmail()).isEqualTo("ada@example.com");
    }

    @Test
    void createLeavesTheIdsToTheDatabase() {
        when(personRepository.findById(1L)).thenReturn(Optional.of(author));
        saveReturnsItsArgument();

        workoutServiceImpl.create(
                1L, new CreateWorkoutRequest("Arm Day", "Mostly arms", List.of(curlRequest())));

        Workout saved = captureSaved();
        assertThat(saved.getId()).isNull();
        assertThat(saved.getExercises())
                .extracting(Exercise::getId)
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
        when(personRepository.findById(1L)).thenReturn(Optional.of(author));

        assertThatThrownBy(() -> workoutServiceImpl.create(
                1L, new CreateWorkoutRequest("", "Mostly arms", List.of(curlRequest()))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Workout name cannot be empty");

        verifyNoInteractions(workoutRepository);
    }

    @Test
    void getByIdReturnsTheWorkout() {
        when(workoutRepository.findById(5L)).thenReturn(Optional.of(stored()));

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
        when(workoutRepository.findByAuthorId(1L)).thenReturn(List.of(stored()));

        assertThat(workoutServiceImpl.getByAuthor(1L))
                .extracting(Workout::getName)
                .containsExactly("Arm Day");
    }

    @Test
    void updateChangesOnlyTheFieldsThatWereSupplied() {
        when(workoutRepository.findById(5L)).thenReturn(Optional.of(stored()));
        saveReturnsItsArgument();

        Workout result = workoutServiceImpl.update(5L, new UpdateWorkoutRequest("Arm Day v2", null, null));

        assertThat(result.getId()).isEqualTo(5L);
        assertThat(result.getName()).isEqualTo("Arm Day v2");
        assertThat(result.getDescription()).isEqualTo("Mostly arms");
        assertThat(result.getExercises()).hasSize(1);
    }

    @Test
    void updateKeepsTheExistingExercisesWhenNoneAreGiven() {
        when(workoutRepository.findById(5L)).thenReturn(Optional.of(stored()));
        saveReturnsItsArgument();

        workoutServiceImpl.update(5L, new UpdateWorkoutRequest("Arm Day v2", null, null));

        assertThat(captureSaved().getExercises())
                .as("an untouched exercise keeps its id, so orphanRemoval deletes nothing")
                .extracting(Exercise::getId)
                .containsExactly(7L);
    }

    @Test
    void updateReplacesTheExerciseListWhenOneIsGiven() {
        when(workoutRepository.findById(5L)).thenReturn(Optional.of(stored()));
        saveReturnsItsArgument();

        Workout result = workoutServiceImpl.update(5L, new UpdateWorkoutRequest(null, null, List.of(squatRequest())));

        assertThat(result.getName()).isEqualTo("Arm Day");
        assertThat(result.getExercises())
                .extracting(Exercise::getName)
                .containsExactly("Squat");
        assertThat(captureSaved().getExercises())
                .as("the replacement is new, so the old exercise is left for orphanRemoval")
                .extracting(Exercise::getId)
                .containsOnlyNulls();
    }

    @Test
    void updateRejectsAnInvalidValueBeforeSaving() {
        when(workoutRepository.findById(5L)).thenReturn(Optional.of(stored()));

        assertThatThrownBy(() -> workoutServiceImpl.update(5L, new UpdateWorkoutRequest("", null, null)))
                .isInstanceOf(IllegalArgumentException.class);

        verify(workoutRepository, never()).save(any());
    }

    @Test
    void updateFailsWhenTheWorkoutIsMissing() {
        when(workoutRepository.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> workoutServiceImpl.update(5L, new UpdateWorkoutRequest("Arm Day v2", null, null)))
                .isInstanceOf(NotFoundException.class);

        verify(workoutRepository, never()).save(any());
    }

    @Test
    void deleteRemovesAnExistingWorkout() {
        when(workoutRepository.existsById(5L)).thenReturn(true);

        workoutServiceImpl.delete(5L);

        verify(workoutRepository).deleteById(5L);
    }

    @Test
    void deleteIsRefusedWhileTheWorkoutIsStillAssigned() {
        when(workoutRepository.existsById(5L)).thenReturn(true);
        when(workoutAssignmentRepository.existsByWorkoutId(5L)).thenReturn(true);

        assertThatThrownBy(() -> workoutServiceImpl.delete(5L))
                .as("IllegalStateException is answered with 409 Conflict")
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("still assigned");

        verify(workoutRepository, never()).deleteById(anyLong());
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
