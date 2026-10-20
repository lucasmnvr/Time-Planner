package com.timeplanner.dto;

import jakarta.validation.constraints.NotBlank;

public record RecipeEditDTO(
        @NotBlank(message = "Value cannot be empty!")
        String value
) { }
