package com.fitforge.persistence.interfaces;

import com.fitforge.domain.people.IndividualUser;

import java.util.List;
import java.util.Optional;

/**
 * The business layer's view of individual-user (client) storage.
 *
 * <p>A client shares its identity with its person, so the id used here is the person's id.
 *
 * @see WorkoutRepository for why these interfaces are hand-written
 */
public interface IndividualUserRepository {

    /**
     * Stores the client and its person.
     *
     * <p>{@link IndividualUser} carries no reference to its coach — the domain models that
     * relationship only from {@link com.fitforge.domain.people.Coach}'s side — so this method
     * never changes which coach a client belongs to. An existing client keeps the coach it
     * already had; a new one starts without one. Use {@link CoachRepository#save} to attach a
     * client to a coach.
     */
    IndividualUser save(IndividualUser individualUser);

    Optional<IndividualUser> findById(Long id);

    List<IndividualUser> findByCoachId(Long coachId);

    Optional<IndividualUser> findByPersonEmail(String email);
}
