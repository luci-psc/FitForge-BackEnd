package FitForge.FitForge.controller.dto.update;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateCoachRequest(
    @NotBlank(message = "First name must not be blank")
    @Size(max = 100, message = "First name must be 100 characters at most")
    String firstName,

    @NotBlank(message = "Last name must not be blank")
    @Size(max = 100, message = "Last name must be 100 characters at most")
    String lastName,

    @NotBlank(message = "email is required")
    @Pattern(regexp =
            "^[^@\\s]+@[^@\\s]+\\.[a-zA-Z]{2,}$", message = "Email must be in the format name@domain.tld")
    String email
) {}
