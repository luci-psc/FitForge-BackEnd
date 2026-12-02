package com.fitforge.domain.people;

import com.fitforge.enums.RoleType;
import lombok.Getter;

import java.util.Objects;

@Getter
public final class Coach implements PersonRole {

    private final Long personId;

    public Coach(Long personId) {
        if (personId == null) {
            throw new IllegalArgumentException("A coach must belong to a stored person");
        }
        this.personId = personId;
    }

    @Override
    public RoleType type() {
        return RoleType.COACH;
    }

    public void addClient(IndividualUser client) {
        if (client == null) {
            throw new IllegalArgumentException("Client must not be null");
        }
        if (Objects.equals(personId, client.getPersonId())) {
            throw new IllegalArgumentException("A coach cannot coach themselves");
        }
        if (coaches(client)) {
            throw new IllegalArgumentException("Client is already assigned to this coach");
        }
        if (client.isClient()) {
            throw new IllegalArgumentException("Client already has a different coach");
        }
        client.assignCoach(personId);
    }

    public void removeClient(IndividualUser client) {
        if (!coaches(client)) {
            throw new IllegalArgumentException("That individual user is not a client of this coach");
        }
        client.clearCoach();
    }

    public boolean coaches(IndividualUser client) {
        return client != null && Objects.equals(personId, client.getCoachId());
    }
}
