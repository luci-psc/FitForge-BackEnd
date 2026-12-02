package com.fitforge.business.dto.create;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record IndividualUserProfileRequest(
        @NotNull(message = "height is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "Height must be between 0 and 2.80")
        @DecimalMax(value = "2.80", message = "Height must be between 0 and 2.80")
        Float height,

        @NotNull(message = "weight is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "Weight must be between 0 and 635")
        @DecimalMax(value = "635.0", message = "Weight must be between 0 and 635")
        Float weight,

        @NotNull(message = "age is required")
        @Min(value = 18, message = "Age must be between 18 and 100")
        @Max(value = 100, message = "Age must be between 18 and 100")
        Integer age
) {}
