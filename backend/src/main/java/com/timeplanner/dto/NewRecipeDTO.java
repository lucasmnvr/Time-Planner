package com.timeplanner.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record NewRecipeDTO(
        @NotBlank(message = "Title cannot be empty!")
        String title,

        @NotBlank(message = "Ingredients cannot be empty!")
        String ingredients,

        @NotBlank(message = "Preparation cannot be empty!")
        String preparation,

        @Min(value = 0, message = "Calories cannot be negative!")
        int calories,

        @Min(value = 0, message = "Protein cannot be negative!")
        int protein,

        @Min(value = 0, message = "Carbs cannot be negative!")
        int carbs,

        @Min(value = 0, message = "Fats cannot be negative!")
        int fats,

        boolean isRecipe
) { }
