package com.timeplanner.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record VerifyDTO(
        @Email
        @NotBlank(message = "The email cannot be empty!")
        String email,
        @NotBlank(message = "The code cannot be empty!")
        String otpCode,
        boolean rememberMe
) {
}
