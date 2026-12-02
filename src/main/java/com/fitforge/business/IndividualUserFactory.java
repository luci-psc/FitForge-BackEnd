package com.fitforge.business;

import com.fitforge.business.dto.create.AddRoleRequest;
import com.fitforge.business.dto.create.IndividualUserProfileRequest;
import com.fitforge.domain.people.IndividualUser;
import com.fitforge.domain.people.PersonRole;
import com.fitforge.enums.RoleType;
import org.springframework.stereotype.Component;

@Component
public class IndividualUserFactory implements PersonRoleFactory {

    @Override
    public RoleType supports() {
        return RoleType.INDIVIDUAL_USER;
    }

    @Override
    public PersonRole create(Long personId, AddRoleRequest request) {
        IndividualUserProfileRequest profile = request.individualUser();
        if (profile == null) {
            throw new IllegalArgumentException(
                    "individualUser with height, weight and age is required for the "
                            + RoleType.INDIVIDUAL_USER + " role");
        }

        return new IndividualUser(personId, profile.height(), profile.weight(), profile.age());
    }
}
