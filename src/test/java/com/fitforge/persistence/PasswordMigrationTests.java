package com.fitforge.persistence;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.assertj.core.api.Assertions.assertThat;

/** Has its own database: V4 only matters for rows that existed before it ran. */
@Testcontainers
class PasswordMigrationTests {

    @Container
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:16-alpine");

    private static void migrateTo(DriverManagerDataSource dataSource, String version) {
        Flyway.configure().dataSource(dataSource).target(version).load().migrate();
    }

    @Test
    void existingPlaintextPasswordsBecomeHashesTheAppAccepts() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource(
                POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword());
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);

        migrateTo(dataSource, "3");
        jdbc.update("insert into person (first_name, last_name, email, password) "
                + "values ('Old', 'Account', 'old@example.com', 'password1')");
        migrateTo(dataSource, "4");

        String stored = jdbc.queryForObject("select password from person", String.class);
        assertThat(stored).startsWith("$2a$10$");
        assertThat(new BCryptPasswordEncoder().matches("password1", stored)).isTrue();
    }
}
