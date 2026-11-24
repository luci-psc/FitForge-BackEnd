-- FitForge initial schema.
--
-- Mirrors the domain model in com.fitforge.domain. The CHECK constraints
-- restate the invariants enforced by the validating setters on the domain
-- classes; the domain remains the primary guard, these are defence in depth.

CREATE TABLE person (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name  VARCHAR(100) NOT NULL,
    email      VARCHAR(255) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL
);

-- Coach and individual_user use derived identity: person_id is both the
-- primary key and the foreign key, because the domain Coach/IndividualUser
-- carry no id of their own and identify through their composed Person.
CREATE TABLE coach (
    person_id BIGINT PRIMARY KEY REFERENCES person (id) ON DELETE CASCADE
);

CREATE TABLE individual_user (
    person_id BIGINT PRIMARY KEY REFERENCES person (id) ON DELETE CASCADE,
    height    REAL    NOT NULL CHECK (height > 0 AND height <= 2.80),
    weight    REAL    NOT NULL CHECK (weight > 0 AND weight <= 635),
    age       INTEGER NOT NULL CHECK (age >= 18 AND age <= 100),
    coach_id  BIGINT REFERENCES coach (person_id) ON DELETE SET NULL
);

CREATE INDEX idx_individual_user_coach ON individual_user (coach_id);

-- author_id references person, not coach or individual_user: both kinds of
-- person author workouts, for different purposes.
CREATE TABLE workout (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    description VARCHAR(500) NOT NULL,
    author_id   BIGINT       NOT NULL REFERENCES person (id)
);

CREATE INDEX idx_workout_author ON workout (author_id);

-- Exercises are owned by exactly one workout: a fresh row per workout, even
-- when the name repeats. muscle_group is unconstrained by the workout, so a
-- leg exercise may appear in an arm workout.
--
-- (workout_id, position) is a plain index rather than UNIQUE on purpose:
-- Hibernate reorders an @OrderColumn list with one UPDATE per row, which
-- transiently duplicates a position and would trip a non-deferred constraint.
CREATE TABLE exercise (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    workout_id   BIGINT       NOT NULL REFERENCES workout (id) ON DELETE CASCADE,
    position     INTEGER      NOT NULL,
    name         VARCHAR(100) NOT NULL,
    description  VARCHAR(500) NOT NULL,
    sets         INTEGER      NOT NULL CHECK (sets BETWEEN 1 AND 20),
    reps         INTEGER      NOT NULL CHECK (reps BETWEEN 1 AND 100),
    weight       REAL         NOT NULL CHECK (weight >= 0 AND weight <= 400),
    muscle_group VARCHAR(32)  NOT NULL
);

CREATE INDEX idx_exercise_workout ON exercise (workout_id, position);

CREATE TABLE workout_assignment (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    workout_id  BIGINT  NOT NULL REFERENCES workout (id),
    client_id   BIGINT  NOT NULL REFERENCES individual_user (person_id),
    coach_id    BIGINT  NOT NULL REFERENCES coach (person_id),
    assigned_on DATE    NOT NULL,
    due_date    DATE,
    completed   BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE INDEX idx_assignment_client ON workout_assignment (client_id);
CREATE INDEX idx_assignment_coach ON workout_assignment (coach_id);