package com.fitforge.business.dto.create;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreatePersonRequest(
        @NotBlank(message = "First name must not be blank")
        @Size(max = 100, message = "First name must be 100 characters at most")
        String firstName,

        @NotBlank(message = "Last name must not be blank")
        @Size(max = 100, message = "Last name must be 100 characters at most")
        String lastName,

        @NotBlank(message = "email is required")
        @Pattern(regexp = "^[^@\\s]+@[^@\\s]+\\.[a-zA-Z]{2,}$",
                message = "Email must be in the format name@domain.tld")
        String email,

        @NotBlank(message = "password is required")
        @Size(min = 7, message = "Password must be at least 7 characters and contain a digit")
        @Size(max = 72, message = "Password must be 72 characters at most")
        @Pattern(regexp = ".*\\d.*",
                message = "Password must be at least 7 characters and contain a digit")
        String password
) {}
