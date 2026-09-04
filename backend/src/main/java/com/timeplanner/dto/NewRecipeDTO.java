package com.timeplanner.dto;

public record NewRecipeDTO(
        String title,
        String ingredients,
        String preparation,
        int calories,
        int protein,
        int carbs,
        int fats,
        boolean is_recipe
) { }
