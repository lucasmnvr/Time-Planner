package com.timeplanner.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record NewMealDTO(
        @NotNull(message = "Recipe ID is mandatory")
        Long recipeId,

        @Positive(message = "Servings must be a positive number")
        float servings
) { }
