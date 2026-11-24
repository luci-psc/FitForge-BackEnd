package com.fitforge.persistence.mapper;

import com.fitforge.domain.people.IndividualUser;
import com.fitforge.persistence.IndividualUserEntity;
import com.fitforge.persistence.PersonEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class IndividualUserEntityMapper {

    private final PersonEntityMapper personEntityMapper;

    public IndividualUser toDomain(IndividualUserEntity entity) {
        if (entity == null) {
            return null;
        }
        return new IndividualUser(
                personEntityMapper.toDomain(entity.getPerson()),
                entity.getHeight(),
                entity.getWeight(),
                entity.getAge()
        );
    }

    /**
     * Copies the client's own fields onto the row.
     *
     * <p>Leaves {@code coach} untouched: {@link IndividualUser} has no reference to its coach,
     * since the domain models that relationship from {@link com.fitforge.domain.people.Coach}'s
     * side. Writing it here would mean inventing a value the domain never supplied.
     */
    public void updateEntity(IndividualUserEntity entity, IndividualUser individualUser) {
        if (entity.getPerson() == null) {
            entity.setPerson(new PersonEntity());
        }
        personEntityMapper.updateEntity(entity.getPerson(), individualUser.getPerson());
        entity.setHeight(individualUser.getHeight());
        entity.setWeight(individualUser.getWeight());
        entity.setAge(individualUser.getAge());
    }
}
