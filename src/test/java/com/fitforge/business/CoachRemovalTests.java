package com.fitforge.business;

import com.fitforge.TestcontainersConfiguration;
import com.fitforge.business.dto.create.AddRoleRequest;
import com.fitforge.business.dto.create.CreateAssignmentRequest;
import com.fitforge.business.dto.create.CreateExerciseRequest;
import com.fitforge.business.dto.create.CreatePersonRequest;
import com.fitforge.business.dto.create.CreateWorkoutRequest;
import com.fitforge.business.dto.create.IndividualUserProfileRequest;
import com.fitforge.domain.people.Person;
import com.fitforge.domain.workouts.WorkoutAssignment;
import com.fitforge.enums.MuscleGroup;
import com.fitforge.enums.RoleType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Runs against a real database, because the rule is carried out by a bulk delete. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc // unused here; keeps the Spring context shared with the controller tests
@Transactional
class CoachRemovalTests {

    @Autowired private PersonService personService;
    @Autowired private WorkoutService workoutService;
    @Autowired private WorkoutAssignmentService assignmentService;

    private Long coachId;
    private Long clientId;
    private Long otherClientId;
    private Long workoutId;

    @BeforeEach
    void createCoachWithTwoClients() {
        coachId = register("coach@example.com");
        personService.addRole(coachId, new AddRoleRequest(RoleType.COACH, null));
        clientId = registerClient("client@example.com");
        otherClientId = registerClient("other@example.com");
        workoutId = workoutService.create(coachId, new CreateWorkoutRequest(
                "Arm Day", "Mostly arms",
                List.of(new CreateExerciseRequest(3, 10, 20f, "Bicep Curl", "Curl the bar",
                        MuscleGroup.BICEPS)))).getId();
    }

    private Long register(String email) {
        return personService.register(
                new CreatePersonRequest("Test", "Person", email, "password1")).getId();
    }

    private Long registerClient(String email) {
        Long id = register(email);
        personService.addRole(id, new AddRoleRequest(
                RoleType.INDIVIDUAL_USER, new IndividualUserProfileRequest(1.8f, 80f, 30)));
        personService.assignCoach(id, coachId);
        return id;
    }

    private WorkoutAssignment assign(Long toClientId) {
        return assignmentService.assign(coachId, new CreateAssignmentRequest(workoutId, toClientId, null));
    }

    @Test
    void removingTheCoachDeletesOnlyThatClientsAssignments() {
        assignmentService.complete(assign(clientId).getId());
        assign(clientId);
        Long othersAssignment = assign(otherClientId).getId();

        Person former = personService.removeCoach(clientId);

        assertThat(former.individualUser().orElseThrow().isClient()).isFalse();
        assertThat(personService.getById(clientId).individualUser().orElseThrow().isClient())
                .as("the removal reached the database")
                .isFalse();
        assertThat(assignmentService.getByClient(clientId))
                .as("completed and open assignments are both gone")
                .isEmpty();
        assertThat(assignmentService.getByCoach(coachId))
                .extracting(WorkoutAssignment::getId)
                .containsExactly(othersAssignment);
    }

    @Test
    void anAssignedWorkoutCanBeDeletedOnlyAfterItsAssignmentsAreGone() {
        assign(clientId);

        assertThatThrownBy(() -> workoutService.delete(workoutId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("still assigned");

        personService.removeCoach(clientId);
        workoutService.delete(workoutId);

        assertThat(workoutService.getByAuthor(coachId)).isEmpty();
    }

    @Test
    void removingACoachFailsWhenThereIsNone() {
        personService.removeCoach(clientId);

        assertThatThrownBy(() -> personService.removeCoach(clientId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("has no coach");
    }
}
