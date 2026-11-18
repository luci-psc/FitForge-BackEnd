package com.fitforge.business.dto.retrieve;

public record PersonResponse (
    Long id,
    String firstName,
    String lastName,
    String email
) {}
