package com.fitforge.persistence.mapper;

import com.fitforge.domain.people.Coach;
import com.fitforge.persistence.CoachEntity;
import com.fitforge.persistence.IndividualUserEntity;
import com.fitforge.persistence.PersonEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CoachEntityMapper {

    private final PersonEntityMapper personEntityMapper;
    private final IndividualUserEntityMapper individualUserEntityMapper;

    public Coach toDomain(CoachEntity entity) {
        if (entity == null) {
            return null;
        }

        Coach coach = new Coach(personEntityMapper.toDomain(entity.getPerson()));
        for (IndividualUserEntity client : entity.getClients()) {
            coach.addClient(individualUserEntityMapper.toDomain(client));
        }
        return coach;
    }

    /**
     * Copies the coach's own fields onto the row.
     *
     * <p>Leaves the client list alone. {@code CoachEntity.clients} is the inverse side of the
     * association ({@code mappedBy = "coach"}), so assigning to it writes nothing; the coach
     * column lives on the client row. Attaching clients is therefore the repository's job, not
     * the mapper's — it needs the managed client rows to do it.
     */
    public void updateEntity(CoachEntity entity, Coach coach) {
        if (entity.getPerson() == null) {
            entity.setPerson(new PersonEntity());
        }
        personEntityMapper.updateEntity(entity.getPerson(), coach.getPerson());
    }
}
