package com.timeplanner.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record EmailDTO(
     @Email
     @NotBlank(message = "The email cannot be empty!")
     String email
) { }