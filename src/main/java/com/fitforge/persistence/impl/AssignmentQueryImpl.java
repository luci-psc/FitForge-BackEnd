package com.fitforge.persistence.impl;

import com.fitforge.persistence.interfaces.AssignmentQuery;
import com.fitforge.persistence.jooq.tables.Person;
import com.fitforge.persistence.readmodel.AssignmentSummary;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.jooq.Records;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

import static com.fitforge.persistence.jooq.Tables.PERSON;
import static com.fitforge.persistence.jooq.Tables.WORKOUT;
import static com.fitforge.persistence.jooq.Tables.WORKOUT_ASSIGNMENT;
import static org.jooq.impl.DSL.concat;
import static org.jooq.impl.DSL.inline;
import static org.jooq.impl.DSL.localDateDiff;
import static org.jooq.impl.DSL.val;

/**
 * Answers assignment questions with jOOQ. Package-private: the application depends on
 * {@link AssignmentQuery}, never on this class.
 *
 * <p>The tables and columns come from {@code com.fitforge.persistence.jooq}, which the build
 * generates from the Flyway migrations. Nothing here is a string: rename a column in a migration
 * and this stops compiling.
 */
@Repository
@RequiredArgsConstructor
class AssignmentQueryImpl implements AssignmentQuery {

    private final DSLContext dsl;

    @Override
    public List<AssignmentSummary> findOverdue(LocalDate asOf) {
        // The same table twice, so each join needs its own alias - exactly as in SQL.
        Person client = PERSON.as("client");
        Person coach = PERSON.as("coach");

        return dsl
                .select(
                        WORKOUT_ASSIGNMENT.ID,
                        WORKOUT.ID,
                        WORKOUT.NAME,
                        concat(client.FIRST_NAME, inline(" "), client.LAST_NAME),
                        concat(coach.FIRST_NAME, inline(" "), coach.LAST_NAME),
                        WORKOUT_ASSIGNMENT.ASSIGNED_ON,
                        WORKOUT_ASSIGNMENT.DUE_DATE,
                        localDateDiff(val(asOf), WORKOUT_ASSIGNMENT.DUE_DATE))
                .from(WORKOUT_ASSIGNMENT)
                .join(WORKOUT).on(WORKOUT.ID.eq(WORKOUT_ASSIGNMENT.WORKOUT_ID))
                .join(client).on(client.ID.eq(WORKOUT_ASSIGNMENT.CLIENT_ID))
                .join(coach).on(coach.ID.eq(WORKOUT_ASSIGNMENT.COACH_ID))
                .where(WORKOUT_ASSIGNMENT.COMPLETED.isFalse())
                .and(WORKOUT_ASSIGNMENT.DUE_DATE.lt(asOf))
                .orderBy(WORKOUT_ASSIGNMENT.DUE_DATE.asc())
                .fetch(Records.mapping(AssignmentSummary::new));
    }
}
