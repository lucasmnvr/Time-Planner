package com.timeplanner.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginDTO (
        @NotBlank(message = "The email cannot be empty!")
        @Email
        String email,
        @NotBlank(message = "The password is necessary!")
        String password
) { }
