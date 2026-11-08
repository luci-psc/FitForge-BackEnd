package FitForge.FitForge.controller.dto.update;

import jakarta.validation.constraints.*;

public record UpdateIndividualUserRequest(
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

    @NotNull(message = "height is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Height must be between 0 and 2.80")
    @DecimalMax(value = "2.80", message = "Height must be between 0 and 2.80")
    Float height,

    @NotNull(message = "weight is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Weight must be between 0 and 635")
    @DecimalMax(value = "635.0", message = "Weight must be between 0 and 635")
    Float weight,

    @NotNull(message = "age is required")
    @Min(value = 19, message = "Age must be between 19 and 100")
    @Max(value = 100, message = "Age must be between 19 and 100")
    Integer age
) {}
