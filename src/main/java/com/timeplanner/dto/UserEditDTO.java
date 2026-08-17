package com.timeplanner.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UserEditDTO(
        String username,
        @Email(message = "Email format is not valid!")
        String email,
        @Size(min=8, message = "The password must have minimum 8 characters!")
        String password
) { }
