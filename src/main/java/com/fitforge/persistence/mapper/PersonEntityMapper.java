package com.fitforge.persistence.mapper;

import com.fitforge.domain.people.Person;
import com.fitforge.persistence.PersonEntity;
import org.springframework.stereotype.Component;

/**
 * Hand-written rather than generated: {@link Person} takes its id through a
 * constructor, and MapStruct cannot pick between a domain class's constructors
 * without an annotation on the domain class itself.
 */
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
}
