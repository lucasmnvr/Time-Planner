package com.timeplanner.service;

import com.timeplanner.model.Day;
import com.timeplanner.model.Meal;
import com.timeplanner.model.Recipe;

import java.util.List;

public interface MealServiceInterface
{
    Meal addMeal(Long userId, Long dayId, Long recipeId, float servings);
    Meal editRecipe(Long userId, Long dayId, Long mealId, Long recipeId);
    Meal editServings(Long userId, Long dayId, Long mealId, float servings);
    void deleteMeal(Long userId, Long dayId, Long mealId);
    List<Meal> getMealsOfDay(Long userId, Long dayId);
    Meal getMeal(Long userId, Long dayId, Long mealId);
}
