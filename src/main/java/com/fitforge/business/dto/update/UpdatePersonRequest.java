package com.fitforge.business.dto.update;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdatePersonRequest(
        @Size(max = 100, message = "First name must be 100 characters at most")
        String firstName,

        @Size(max = 100, message = "Last name must be 100 characters at most")
        String lastName,

        @Pattern(regexp = "^[^@\\s]+@[^@\\s]+\\.[a-zA-Z]{2,}$",
                message = "Email must be in the format name@domain.tld")
        String email
) {}
