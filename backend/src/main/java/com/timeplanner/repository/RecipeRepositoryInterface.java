package com.timeplanner.repository;

import com.timeplanner.model.Recipe;
import com.timeplanner.model.User;

import java.util.List;

public interface RecipeRepositoryInterface
{
    Recipe addRecipe(Recipe recipe);
    Recipe editRecipe(Recipe recipe);
    void deleteRecipe(Recipe recipe);
    Recipe getRecipeById(Long id);
    List<Recipe> getRecipesOfUser(User user);
    List<Recipe> getQuickRecipesOfUser(User user);
}
