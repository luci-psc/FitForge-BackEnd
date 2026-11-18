package com.fitforge;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Provisions a throwaway Postgres for the test context.
 *
 * <p>{@code @ServiceConnection} contributes the datasource properties at
 * runtime, so the environment-variable placeholders in the main
 * application.properties are never evaluated during tests.
 *
 * <p>Flyway then builds the schema inside the fresh container and
 * {@code ddl-auto=validate} checks the entities against it, so every test run
 * verifies that the migration and the entity mappings still agree.
 *
 * <p>The import is {@code org.testcontainers.postgresql.PostgreSQLContainer}:
 * Testcontainers 2.x moved the class out of {@code org.testcontainers.containers}
 * and dropped its self-referential generic, so it is used unparameterized.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Bean
    @ServiceConnection
    PostgreSQLContainer postgresContainer() {
        return new PostgreSQLContainer("postgres:16-alpine");
    }
}