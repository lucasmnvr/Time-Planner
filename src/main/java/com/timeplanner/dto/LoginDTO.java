package com.timeplanner.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginDTO (
        @NotBlank(message = "The username cannot be empty!")
        String username,
        @NotBlank(message = "The password is necessary!")
        String password
) { }
