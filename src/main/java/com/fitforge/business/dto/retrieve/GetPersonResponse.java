package com.fitforge.business.dto.retrieve;

import com.fitforge.enums.RoleType;

import java.util.Set;

public record GetPersonResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        Set<RoleType> roles,
        IndividualUserResponse individualUser
) {}
