package com.fitforge.persistence.interfaces;

import com.fitforge.domain.people.Coach;

import java.util.Optional;

/**
 * The business layer's view of coach storage.
 *
 * <p>A coach shares its identity with its person, so the id used here is the person's id.
 *
 * @see WorkoutRepository for why these interfaces are hand-written
 */
public interface CoachRepository {

    /**
     * Stores the coach, its person, and which clients belong to it.
     *
     * <p>The domain models the coach-client relationship from the coach's side only
     * ({@link Coach#getClients()}), so this is the operation that decides a client's coach.
     * Clients themselves must already exist; see {@link IndividualUserRepository#save}.
     */
    Coach save(Coach coach);

    Optional<Coach> findById(Long id);

    Optional<Coach> findByPersonEmail(String email);
}
