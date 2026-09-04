package com.timeplanner.service;

import com.timeplanner.model.Recipe;
import com.timeplanner.model.User;

import java.util.List;

public interface RecipeServiceInterface
{
    Recipe addRecipe(Long userId, String title, String ingredients, String preparation, int calories, int protein, int carbs, int fats, boolean is_recipe);
    Recipe editTitle(Long userId, Long recipeId, String title);
    Recipe editIngredients(Long userId, Long recipeId, String ingredients);
    Recipe editPreparation(Long userId, Long recipeId, String preparation);
    Recipe editCalories(Long userId, Long recipeId, int calories);
    Recipe editProtein(Long userId, Long recipeId, int protein);
    Recipe editCarbs(Long userId, Long recipeId, int carbs);
    Recipe editFats(Long userId, Long recipeId, int fats);
    void deleteRecipe(Long userId, Long recipeId);
    List<Recipe> getRecipesOfUser(Long userId);
    List<Recipe> getQuickRecipesOfUser(Long userId);
    Recipe getRecipe(Long userId, Long recipeId);
}
