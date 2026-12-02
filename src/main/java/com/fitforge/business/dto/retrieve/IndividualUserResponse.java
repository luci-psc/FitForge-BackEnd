package com.fitforge.business.dto.retrieve;

public record IndividualUserResponse(
        Float height,
        Float weight,
        Integer age,
        Long coachId,
        boolean isClient
) {}
