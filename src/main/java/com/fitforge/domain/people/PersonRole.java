package com.fitforge.domain.people;

import com.fitforge.enums.RoleType;

public sealed interface PersonRole permits Coach, IndividualUser {

    RoleType type();

    Long getPersonId();
}
