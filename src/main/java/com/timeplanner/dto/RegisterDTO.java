package com.timeplanner.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterDTO(
        @NotBlank(message = "The username cannot be empty!")
        String username,
        @NotBlank(message = "The email is necessary!")
        @Email(message = "Email format is invalid!")
        String email,
        @NotBlank(message = "The password is necessary!")
        @Size(min=8, message = "The password must have minimum 8 characters!")
        String password
) { }
