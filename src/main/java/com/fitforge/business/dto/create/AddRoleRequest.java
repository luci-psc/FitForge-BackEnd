package com.fitforge.business.dto.create;

import com.fitforge.enums.RoleType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record AddRoleRequest(
        @NotNull(message = "role is required")
        RoleType role,

        @Valid
        IndividualUserProfileRequest individualUser
) {}
