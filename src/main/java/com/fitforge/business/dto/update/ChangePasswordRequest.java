package com.fitforge.business.dto.update;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
    @NotBlank(message = "Current password is required")
    String currentPassword,

    @NotBlank(message = "New password is required")
    @Size(min = 7, message = "Password must be at least 7 characters and contain a digit")
    @Size(max = 72, message = "Password must be 72 characters at most")
    @Pattern(regexp = ".*\\d.*", message = "Password must be at least 7 characters and contain a digit")
    String newPassword
) {
}
