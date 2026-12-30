package com.fitforge.controller;

import com.fitforge.TestcontainersConfiguration;
import com.fitforge.business.dto.create.CreatePersonRequest;
import com.fitforge.business.dto.create.LoginRequest;
import com.fitforge.business.dto.update.ChangePasswordRequest;
import com.fitforge.configuration.JwtProperties;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Sends real tokens through the real security filters; nothing here is mocked. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthControllerTests {

    private static final String EMAIL = "grace@example.com";
    private static final String PASSWORD = "password1";

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private EntityManager entityManager;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtEncoder jwtEncoder;
    @Autowired private JwtDecoder jwtDecoder;

    private ResultActions postJson(String url, Object body) throws Exception {
        return mockMvc.perform(post(url)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)));
    }

    private ResultActions register(String email, String password) throws Exception {
        return postJson("/auth/register", new CreatePersonRequest("Grace", "Hopper", email, password));
    }

    private ResultActions login(String email, String password) throws Exception {
        return postJson("/auth/login", new LoginRequest(email, password));
    }

    private ResultActions getPerson(Long id, String token) throws Exception {
        return mockMvc.perform(get("/people/{id}", id)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token));
    }

    private String field(ResultActions result, String name) throws Exception {
        return objectMapper.readTree(result.andReturn().getResponse().getContentAsString())
                .get(name).asString();
    }

    private Long registerGrace() throws Exception {
        return Long.valueOf(field(register(EMAIL, PASSWORD).andExpect(status().isCreated()), "id"));
    }

    private String tokenFor(Long personId, String issuer, Instant expiresAt) {
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject(personId.toString())
                .issuedAt(expiresAt.minus(Duration.ofHours(1)))
                .expiresAt(expiresAt)
                .build();
        return jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
    }

    @Test
    void registerStoresAHashAndNeverReturnsThePassword() throws Exception {
        ResultActions result = register(EMAIL, PASSWORD)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(EMAIL))
                .andExpect(jsonPath("$.roles.length()").value(0))
                .andExpect(jsonPath("$.password").doesNotExist());
        result.andExpect(header().string("Location", "/people/" + field(result, "id")));

        String stored = entityManager
                .createQuery("select p.password from PersonEntity p where p.email = :email", String.class)
                .setParameter("email", EMAIL)
                .getSingleResult();
        assertThat(stored).isNotEqualTo(PASSWORD);
        assertThat(passwordEncoder.matches(PASSWORD, stored)).isTrue();
    }

    @Test
    void registerRefusesAnEmailThatIsTaken() throws Exception {
        registerGrace();

        register(EMAIL, "different2").andExpect(status().isBadRequest());
    }

    @Test
    void registerRefusesPasswordsThatBreakTheRules() throws Exception {
        for (String password : new String[]{"short1", "nodigitshere", "1".repeat(73)}) {
            register(EMAIL, password)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors.password").exists());
        }
    }

    @Test
    void loginReturnsAFiveHourTokenThatOpensProtectedEndpoints() throws Exception {
        Long id = registerGrace();

        ResultActions result = login(EMAIL, PASSWORD)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresInSeconds").value(18000));
        String token = field(result, "accessToken");

        Jwt jwt = jwtDecoder.decode(token);
        assertThat(jwt.getSubject()).isEqualTo(id.toString());
        assertThat(Duration.between(jwt.getIssuedAt(), jwt.getExpiresAt())).isEqualTo(Duration.ofHours(5));
        getPerson(id, token)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(EMAIL));
    }

    @Test
    void wrongPasswordAndUnknownEmailGiveTheSameAnswer() throws Exception {
        registerGrace();

        String wrongPassword = login(EMAIL, "wrong1234").andExpect(status().isUnauthorized())
                .andReturn().getResponse().getContentAsString();
        String unknownEmail = login("nobody@example.com", PASSWORD).andExpect(status().isUnauthorized())
                .andReturn().getResponse().getContentAsString();

        assertThat(wrongPassword).isEqualTo(unknownEmail);
    }

    @Test
    void loginRefusesABlankBody() throws Exception {
        login("", "")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.password").exists());
    }

    @Test
    void protectedEndpointsRefuseMissingAndInvalidTokens() throws Exception {
        Long id = registerGrace();
        Instant later = Instant.now().plus(Duration.ofHours(1));
        String valid = tokenFor(id, JwtProperties.ISSUER, later);
        String otherPersonsPayload = tokenFor(id + 1, JwtProperties.ISSUER, later).split("\\.")[1];
        String[] parts = valid.split("\\.");

        getPerson(id, valid).andExpect(status().isOk());

        mockMvc.perform(get("/people/{id}", id)).andExpect(status().isUnauthorized());
        // Someone else's id under this token's signature.
        getPerson(id, parts[0] + "." + otherPersonsPayload + "." + parts[2])
                .andExpect(status().isUnauthorized());
        getPerson(id, tokenFor(id, JwtProperties.ISSUER, Instant.now().minus(Duration.ofHours(1))))
                .andExpect(status().isUnauthorized());
        getPerson(id, tokenFor(id, "someone-else", later)).andExpect(status().isUnauthorized());
    }

    @Test
    void healthStaysOpenForTheDeploymentChecks() throws Exception {
        mockMvc.perform(get("/actuator/health")).andExpect(status().isOk());
    }

    @Test
    void changingThePasswordReplacesTheOldOne() throws Exception {
        Long id = registerGrace();
        String token = field(login(EMAIL, PASSWORD), "accessToken");

        changePassword(id, token, "wrong1234").andExpect(status().isBadRequest());
        login(EMAIL, PASSWORD).andExpect(status().isOk());

        changePassword(id, token, PASSWORD).andExpect(status().isOk());
        login(EMAIL, "newpassword2").andExpect(status().isOk());
        login(EMAIL, PASSWORD).andExpect(status().isUnauthorized());
    }

    private ResultActions changePassword(Long id, String token, String currentPassword) throws Exception {
        return mockMvc.perform(put("/people/{id}/password", id)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                        new ChangePasswordRequest(currentPassword, "newpassword2"))));
    }
}
