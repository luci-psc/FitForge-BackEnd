package com.fitforge.business;

import com.fitforge.business.dto.create.AddRoleRequest;
import com.fitforge.domain.people.Coach;
import com.fitforge.domain.people.PersonRole;
import com.fitforge.enums.RoleType;
import org.springframework.stereotype.Component;

@Component
public class CoachFactory implements PersonRoleFactory {

    @Override
    public RoleType supports() {
        return RoleType.COACH;
    }

    @Override
    public PersonRole create(Long personId, AddRoleRequest request) {
        return new Coach(personId);
    }
}
