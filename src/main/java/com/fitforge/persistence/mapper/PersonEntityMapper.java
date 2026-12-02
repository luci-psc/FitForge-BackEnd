package com.fitforge.persistence.mapper;

import com.fitforge.domain.people.Coach;
import com.fitforge.domain.people.IndividualUser;
import com.fitforge.domain.people.Person;
import com.fitforge.persistence.PersonEntity;
import org.springframework.stereotype.Component;

@Component
public class PersonEntityMapper {

    public Person toDomain(PersonEntity entity) {
        Person person = toDomainWithoutRoles(entity);
        if (person == null) {
            return null;
        }

        if (entity.getCoachRole() != null) {
            person.assignRole(new Coach(entity.getId()));
        }
        if (entity.getIndividualUserRole() != null) {
            person.assignRole(new IndividualUser(
                    entity.getId(),
                    entity.getIndividualUserRole().getHeight(),
                    entity.getIndividualUserRole().getWeight(),
                    entity.getIndividualUserRole().getAge(),
                    entity.getIndividualUserRole().getCoachId()
            ));
        }

        return person;
    }

    public Person toDomainWithoutRoles(PersonEntity entity) {
        if (entity == null) {
            return null;
        }
        return new Person(
                entity.getId(),
                entity.getFirstName(),
                entity.getLastName(),
                entity.getEmail(),
                entity.getPassword()
        );
    }

    public void updateEntity(PersonEntity entity, Person person) {
        entity.setFirstName(person.getFirstName());
        entity.setLastName(person.getLastName());
        entity.setEmail(person.getEmail());
        entity.setPassword(person.getPassword());
    }
}
