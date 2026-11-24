package com.fitforge.persistence.mapper;

import com.fitforge.domain.people.Person;
import com.fitforge.persistence.PersonEntity;
import org.springframework.stereotype.Component;

@Component
public class PersonEntityMapper {

    public Person toDomain(PersonEntity entity) {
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
