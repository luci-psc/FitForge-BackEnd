package com.fitforge.business.dto.retrieve;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresInSeconds
) {}
