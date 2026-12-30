package com.fitforge.controller;

import com.fitforge.TestcontainersConfiguration;
import com.fitforge.business.dto.create.CreateExerciseRequest;
import com.fitforge.business.dto.create.CreateWorkoutRequest;
import com.fitforge.business.dto.update.UpdateWorkoutRequest;
import com.fitforge.enums.MuscleGroup;
import com.fitforge.persistence.PersonEntity;
import jakarta.persistence.EntityManager;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser
@Transactional
class WorkoutControllerTests {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    // Seeding and counting go through the EntityManager: the repository
    // interfaces are domain-typed and expose no count().
    @Autowired private EntityManager entityManager;

    private Long authorId;

    @BeforeEach
    void createAuthor() {
        PersonEntity author = new PersonEntity();
        author.setFirstName("Ada");
        author.setLastName("Lovelace");
        author.setEmail("ada@example.com");
        author.setPassword("password1");
        entityManager.persist(author);
        entityManager.flush();
        authorId = author.getId();
    }

    private long workoutCount() {
        return entityManager
                .createQuery("select count(w) from WorkoutEntity w", Long.class)
                .getSingleResult();
    }

    private long workoutCount(Long id) {
        return entityManager
                .createQuery("select count(w) from WorkoutEntity w where w.id = :id", Long.class)
                .setParameter("id", id)
                .getSingleResult();
    }

    private CreateWorkoutRequest armDayRequest() {
        return new CreateWorkoutRequest(
                "Arm Day",
                "Mostly arms, one stray leg movement",
                List.of(
                        new CreateExerciseRequest(3, 10, 20.0f, "Bicep Curl",
                                "Curl the bar", MuscleGroup.BICEPS),
                        new CreateExerciseRequest(4, 8, 80.0f, "Squat",
                                "Sit down, stand up", MuscleGroup.LEGS)
                )
        );
    }

    private String json(Object value) throws Exception {
        return objectMapper.writeValueAsString(value);
    }

    private Long createArmDay() throws Exception {
        String body = mockMvc.perform(post("/workouts")
                        .param("authorId", authorId.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(armDayRequest())))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return objectMapper.readTree(body).get("id").asLong();
    }

    @Test
    void postCreatesAWorkoutAndReturnsItWithDerivedFields() throws Exception {
        mockMvc.perform(post("/workouts")
                        .param("authorId", authorId.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(armDayRequest())))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", startsWith("/workouts/")))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Arm Day"))
                .andExpect(jsonPath("$.author.email").value("ada@example.com"))
                .andExpect(jsonPath("$.author.password").doesNotExist())
                .andExpect(jsonPath("$.exercises.length()").value(2))
                .andExpect(jsonPath("$.exercises[0].name").value("Bicep Curl"))
                .andExpect(jsonPath("$.exercises[0].id").isNumber())
                .andExpect(jsonPath("$.bodyRegion").value("FULL_BODY"));

        assertThat(workoutCount()).isEqualTo(1);
    }

    @Test
    void getReturnsAStoredWorkout() throws Exception {
        Long id = createArmDay();

        mockMvc.perform(get("/workouts/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.description").value("Mostly arms, one stray leg movement"))
                .andExpect(jsonPath("$.targetedMuscleGroups.length()").value(2));
    }

    @Test
    void getByAuthorListsOnlyThatAuthorsWorkouts() throws Exception {
        createArmDay();

        mockMvc.perform(get("/workouts").param("authorId", authorId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Arm Day"));

        mockMvc.perform(get("/workouts").param("authorId", "9999999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void patchAppliesOnlyTheSuppliedFields() throws Exception {
        Long id = createArmDay();

        mockMvc.perform(patch("/workouts/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(new UpdateWorkoutRequest("Arm Day v2", null, null))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Arm Day v2"))
                .andExpect(jsonPath("$.description").value("Mostly arms, one stray leg movement"))
                .andExpect(jsonPath("$.exercises.length()").value(2));
    }

    @Test
    void deleteRemovesTheWorkout() throws Exception {
        Long id = createArmDay();

        mockMvc.perform(delete("/workouts/{id}", id))
                .andExpect(status().isNoContent());

        assertThat(workoutCount(id)).isZero();
    }

    @Test
    void invalidPayloadIsRejectedWithFourHundred() throws Exception {
        CreateWorkoutRequest blankName = new CreateWorkoutRequest(
                "", "A description", armDayRequest().exercises());

        mockMvc.perform(post("/workouts")
                        .param("authorId", authorId.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(blankName)))
                .andExpect(status().isBadRequest());

        assertThat(workoutCount()).isZero();
    }

    @Test
    void emptyExerciseListIsRejectedWithFourHundred() throws Exception {
        CreateWorkoutRequest noExercises =
                new CreateWorkoutRequest("Arm Day", "A description", List.of());

        mockMvc.perform(post("/workouts")
                        .param("authorId", authorId.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(noExercises)))
                .andExpect(status().isBadRequest());
    }
}
