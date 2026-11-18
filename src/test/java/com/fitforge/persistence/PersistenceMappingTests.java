package com.fitforge.persistence;

import com.fitforge.TestcontainersConfiguration;
import com.fitforge.enums.MuscleGroup;
import com.fitforge.persistence.repository.CoachRepository;
import com.fitforge.persistence.repository.IndividualUserRepository;
import com.fitforge.persistence.repository.PersonRepository;
import com.fitforge.persistence.repository.WorkoutAssignmentRepository;
import com.fitforge.persistence.repository.WorkoutRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies the entity mappings against a real Postgres.
 *
 * <p>Uses {@code @SpringBootTest} rather than {@code @DataJpaTest} so that
 * Flyway runs and the schema under test is the one the application ships.
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class PersistenceMappingTests {

    @Autowired private EntityManager entityManager;
    @Autowired private PersonRepository personRepository;
    @Autowired private CoachRepository coachRepository;
    @Autowired private IndividualUserRepository individualUserRepository;
    @Autowired private WorkoutRepository workoutRepository;
    @Autowired private WorkoutAssignmentRepository workoutAssignmentRepository;

    private PersonEntity person(String email) {
        PersonEntity person = new PersonEntity();
        person.setFirstName("Test");
        person.setLastName("Person");
        person.setEmail(email);
        person.setPassword("password1");
        return person;
    }

    private ExerciseEntity exercise(String name, MuscleGroup group) {
        ExerciseEntity exercise = new ExerciseEntity();
        exercise.setName(name);
        exercise.setDescription("Description of " + name);
        exercise.setSets(3);
        exercise.setReps(10);
        exercise.setWeight(20f);
        exercise.setMuscleGroup(group);
        return exercise;
    }

    private CoachEntity persistCoach(String email) {
        CoachEntity coach = new CoachEntity();
        coach.setPerson(person(email));
        return coachRepository.saveAndFlush(coach);
    }

    private IndividualUserEntity persistClient(String email, CoachEntity coach) {
        IndividualUserEntity client = new IndividualUserEntity();
        client.setPerson(person(email));
        client.setHeight(1.80f);
        client.setWeight(80f);
        client.setAge(30);
        client.setCoach(coach);
        return individualUserRepository.saveAndFlush(client);
    }

    @Test
    void workoutCascadesItsExercisesAndKeepsTheirOrder() {
        PersonEntity author = personRepository.saveAndFlush(person("author@example.com"));

        WorkoutEntity workout = new WorkoutEntity();
        workout.setName("Arm Day");
        workout.setDescription("Upper body, mostly");
        workout.setAuthor(author);
        workout.getExercises().add(exercise("Bicep Curl", MuscleGroup.BICEPS));
        // A leg exercise on arm day: muscle group is not constrained by the workout.
        workout.getExercises().add(exercise("Squat", MuscleGroup.LEGS));
        workout.getExercises().add(exercise("Tricep Dip", MuscleGroup.TRICEPS));

        Long workoutId = workoutRepository.saveAndFlush(workout).getId();
        entityManager.clear();

        WorkoutEntity reloaded = workoutRepository.findById(workoutId).orElseThrow();
        assertThat(reloaded.getExercises())
                .extracting(ExerciseEntity::getName)
                .containsExactly("Bicep Curl", "Squat", "Tricep Dip");
        assertThat(reloaded.getExercises().get(1).getMuscleGroup()).isEqualTo(MuscleGroup.LEGS);
        assertThat(reloaded.getAuthor().getEmail()).isEqualTo("author@example.com");
    }

    @Test
    void removingAnExerciseDeletesTheRow() {
        PersonEntity author = personRepository.saveAndFlush(person("author2@example.com"));

        WorkoutEntity workout = new WorkoutEntity();
        workout.setName("Leg Day");
        workout.setDescription("Lower body");
        workout.setAuthor(author);
        workout.getExercises().add(exercise("Squat", MuscleGroup.LEGS));
        workout.getExercises().add(exercise("Hip Thrust", MuscleGroup.GLUTES));

        Long workoutId = workoutRepository.saveAndFlush(workout).getId();
        entityManager.clear();

        WorkoutEntity toTrim = workoutRepository.findById(workoutId).orElseThrow();
        toTrim.getExercises().remove(0);
        workoutRepository.saveAndFlush(toTrim);
        entityManager.clear();

        WorkoutEntity trimmed = workoutRepository.findById(workoutId).orElseThrow();
        assertThat(trimmed.getExercises())
                .extracting(ExerciseEntity::getName)
                .containsExactly("Hip Thrust");

        Long orphanCount = entityManager
                .createQuery("select count(e) from ExerciseEntity e", Long.class)
                .getSingleResult();
        assertThat(orphanCount).isEqualTo(1L);
    }

    @Test
    void coachAndClientShareTheirPersonIdentity() {
        CoachEntity coach = persistCoach("coach@example.com");
        entityManager.flush();

        assertThat(coach.getId())
                .as("@MapsId derives the coach id from its person")
                .isEqualTo(coach.getPerson().getId());

        IndividualUserEntity client = persistClient("client@example.com", coach);
        assertThat(client.getId()).isEqualTo(client.getPerson().getId());
        assertThat(client.getId()).isNotEqualTo(coach.getId());

        entityManager.clear();

        List<IndividualUserEntity> clients = individualUserRepository.findByCoachId(coach.getId());
        assertThat(clients).hasSize(1);
        assertThat(clients.get(0).getPerson().getEmail()).isEqualTo("client@example.com");

        CoachEntity reloadedCoach = coachRepository.findById(coach.getId()).orElseThrow();
        assertThat(reloadedCoach.getClients()).hasSize(1);
    }

    @Test
    void assignmentLinksWorkoutClientAndCoach() {
        CoachEntity coach = persistCoach("coach2@example.com");
        IndividualUserEntity client = persistClient("client2@example.com", coach);

        WorkoutEntity workout = new WorkoutEntity();
        workout.setName("Full Body");
        workout.setDescription("Everything, once");
        workout.setAuthor(coach.getPerson());
        workout.getExercises().add(exercise("Deadlift", MuscleGroup.BACK));
        workoutRepository.saveAndFlush(workout);

        WorkoutAssignmentEntity assignment = new WorkoutAssignmentEntity();
        assignment.setWorkout(workout);
        assignment.setClient(client);
        assignment.setAssignedBy(coach);
        assignment.setAssignedOn(LocalDate.now());
        assignment.setDueDate(LocalDate.now().plusDays(7));
        assignment.setCompleted(false);

        Long assignmentId = workoutAssignmentRepository.saveAndFlush(assignment).getId();
        entityManager.clear();

        WorkoutAssignmentEntity reloaded =
                workoutAssignmentRepository.findById(assignmentId).orElseThrow();
        assertThat(reloaded.getWorkout().getName()).isEqualTo("Full Body");
        assertThat(reloaded.getClient().getPerson().getEmail()).isEqualTo("client2@example.com");
        assertThat(reloaded.getAssignedBy().getId()).isEqualTo(coach.getId());
        assertThat(reloaded.isCompleted()).isFalse();

        assertThat(workoutAssignmentRepository.findByClientIdAndCompletedFalse(client.getId()))
                .hasSize(1);
        assertThat(workoutAssignmentRepository.findByAssignedById(coach.getId())).hasSize(1);
    }
}