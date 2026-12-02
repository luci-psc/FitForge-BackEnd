package com.fitforge.business.mapper;

import com.fitforge.business.dto.retrieve.GetPersonResponse;
import com.fitforge.business.dto.retrieve.IndividualUserResponse;
import com.fitforge.business.dto.retrieve.PersonResponse;
import com.fitforge.domain.people.IndividualUser;
import com.fitforge.domain.people.Person;
import org.springframework.stereotype.Component;

@Component
public class PersonDtoMapper {

    public GetPersonResponse toResponse(Person person) {
        if (person == null) {
            return null;
        }
        return new GetPersonResponse(
                person.getId(),
                person.getFirstName(),
                person.getLastName(),
                person.getEmail(),
                person.roles(),
                person.individualUser().map(this::toResponse).orElse(null)
        );
    }

    public IndividualUserResponse toResponse(IndividualUser individualUser) {
        if (individualUser == null) {
            return null;
        }
        return new IndividualUserResponse(
                individualUser.getHeight(),
                individualUser.getWeight(),
                individualUser.getAge(),
                individualUser.getCoachId(),
                individualUser.isClient()
        );
    }

    public PersonResponse toSummary(Person person) {
        if (person == null) {
            return null;
        }
        return new PersonResponse(
                person.getId(),
                person.getFirstName(),
                person.getLastName(),
                person.getEmail()
        );
    }
}
