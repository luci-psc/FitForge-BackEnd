package com.fitforge.persistence;

import com.fitforge.TestcontainersConfiguration;
import com.fitforge.enums.MuscleGroup;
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
 *
 * <p>Goes through {@link EntityManager} rather than the repositories on purpose.
 * What is under test here is JPA-level behaviour — {@code @MapsId} identity
 * sharing, cascade, orphan removal, {@code @OrderColumn} ordering — which the
 * domain-typed repository interfaces deliberately hide behind domain objects.
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class PersistenceMappingTests {

    @Autowired private EntityManager entityManager;

    private PersonEntity persistPerson(String email) {
        PersonEntity person = new PersonEntity();
        person.setFirstName("Test");
        person.setLastName("Person");
        person.setEmail(email);
        person.setPassword("password1");
        entityManager.persist(person);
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
        coach.setPerson(persistPerson(email));
        entityManager.persist(coach);
        return coach;
    }

    private IndividualUserEntity persistClient(String email, CoachEntity coach) {
        IndividualUserEntity client = new IndividualUserEntity();
        client.setPerson(persistPerson(email));
        client.setHeight(1.80f);
        client.setWeight(80f);
        client.setAge(30);
        client.setCoachId(coach == null ? null : coach.getId());
        entityManager.persist(client);
        return client;
    }

    @Test
    void workoutCascadesItsExercisesAndKeepsTheirOrder() {
        PersonEntity author = persistPerson("author@example.com");

        WorkoutEntity workout = new WorkoutEntity();
        workout.setName("Arm Day");
        workout.setDescription("Upper body, mostly");
        workout.setAuthor(author);
        workout.getExercises().add(exercise("Bicep Curl", MuscleGroup.BICEPS));
        // A leg exercise on arm day: muscle group is not constrained by the workout.
        workout.getExercises().add(exercise("Squat", MuscleGroup.LEGS));
        workout.getExercises().add(exercise("Tricep Dip", MuscleGroup.TRICEPS));

        entityManager.persist(workout);
        entityManager.flush();
        Long workoutId = workout.getId();
        entityManager.clear();

        WorkoutEntity reloaded = entityManager.find(WorkoutEntity.class, workoutId);
        assertThat(reloaded.getExercises())
                .as("@OrderColumn persists the list order")
                .extracting(ExerciseEntity::getName)
                .containsExactly("Bicep Curl", "Squat", "Tricep Dip");
        assertThat(reloaded.getExercises().get(1).getMuscleGroup()).isEqualTo(MuscleGroup.LEGS);
        assertThat(reloaded.getAuthor().getEmail()).isEqualTo("author@example.com");
        assertThat(reloaded.getVersion())
                .as("@Version is populated on insert")
                .isNotNull();
    }

    @Test
    void removingAnExerciseDeletesTheRow() {
        PersonEntity author = persistPerson("author2@example.com");

        WorkoutEntity workout = new WorkoutEntity();
        workout.setName("Leg Day");
        workout.setDescription("Lower body");
        workout.setAuthor(author);
        workout.getExercises().add(exercise("Squat", MuscleGroup.LEGS));
        workout.getExercises().add(exercise("Hip Thrust", MuscleGroup.GLUTES));

        entityManager.persist(workout);
        entityManager.flush();
        Long workoutId = workout.getId();
        entityManager.clear();

        WorkoutEntity toTrim = entityManager.find(WorkoutEntity.class, workoutId);
        toTrim.getExercises().remove(0);
        entityManager.flush();
        entityManager.clear();

        WorkoutEntity trimmed = entityManager.find(WorkoutEntity.class, workoutId);
        assertThat(trimmed.getExercises())
                .extracting(ExerciseEntity::getName)
                .containsExactly("Hip Thrust");

        Long orphanCount = entityManager
                .createQuery("select count(e) from ExerciseEntity e", Long.class)
                .getSingleResult();
        assertThat(orphanCount)
                .as("orphanRemoval deletes the detached exercise row")
                .isEqualTo(1L);
    }

    @Test
    void coachAndClientShareTheirPersonIdentity() {
        CoachEntity coach = persistCoach("coach@example.com");
        entityManager.flush();

        assertThat(coach.getId())
                .as("@MapsId derives the coach id from its person")
                .isEqualTo(coach.getPerson().getId());

        IndividualUserEntity client = persistClient("client@example.com", coach);
        entityManager.flush();

        assertThat(client.getId()).isEqualTo(client.getPerson().getId());
        assertThat(client.getId()).isNotEqualTo(coach.getId());

        Long coachId = coach.getId();
        entityManager.clear();

        List<IndividualUserEntity> clients = entityManager
                .createQuery("select u from IndividualUserEntity u where u.coachId = :coachId",
                        IndividualUserEntity.class)
                .setParameter("coachId", coachId)
                .getResultList();
        assertThat(clients).hasSize(1);
        assertThat(clients.get(0).getPerson().getEmail()).isEqualTo("client@example.com");

        CoachEntity reloadedCoach = entityManager.find(CoachEntity.class, coachId);
        assertThat(reloadedCoach.getPerson().getEmail()).isEqualTo("coach@example.com");
    }

    @Test
    void assignmentLinksWorkoutClientAndCoach() {
        CoachEntity coach = persistCoach("coach2@example.com");
        entityManager.flush();
        IndividualUserEntity client = persistClient("client2@example.com", coach);

        WorkoutEntity workout = new WorkoutEntity();
        workout.setName("Full Body");
        workout.setDescription("Everything, once");
        workout.setAuthor(coach.getPerson());
        workout.getExercises().add(exercise("Deadlift", MuscleGroup.BACK));
        entityManager.persist(workout);

        WorkoutAssignmentEntity assignment = new WorkoutAssignmentEntity();
        assignment.setWorkout(workout);
        assignment.setClient(client);
        assignment.setAssignedBy(coach);
        assignment.setAssignedOn(LocalDate.now());
        assignment.setDueDate(LocalDate.now().plusDays(7));
        assignment.setCompleted(false);

        entityManager.persist(assignment);
        entityManager.flush();
        Long assignmentId = assignment.getId();
        Long coachId = coach.getId();
        Long clientId = client.getId();
        entityManager.clear();

        WorkoutAssignmentEntity reloaded =
                entityManager.find(WorkoutAssignmentEntity.class, assignmentId);
        assertThat(reloaded.getWorkout().getName()).isEqualTo("Full Body");
        assertThat(reloaded.getClient().getPerson().getEmail()).isEqualTo("client2@example.com");
        assertThat(reloaded.getAssignedBy().getId()).isEqualTo(coachId);
        assertThat(reloaded.isCompleted()).isFalse();

        assertThat(entityManager
                .createQuery("""
                        select a from WorkoutAssignmentEntity a
                        where a.client.id = :clientId and a.completed = false
                        """, WorkoutAssignmentEntity.class)
                .setParameter("clientId", clientId)
                .getResultList())
                .hasSize(1);

        assertThat(entityManager
                .createQuery("select a from WorkoutAssignmentEntity a where a.assignedBy.id = :coachId",
                        WorkoutAssignmentEntity.class)
                .setParameter("coachId", coachId)
                .getResultList())
                .hasSize(1);
    }
}
