package com.fitforge.business;

import com.fitforge.business.dto.create.AddRoleRequest;
import com.fitforge.domain.people.PersonRole;
import com.fitforge.enums.RoleType;

public interface PersonRoleFactory {

    RoleType supports();

    PersonRole create(Long personId, AddRoleRequest request);
}
