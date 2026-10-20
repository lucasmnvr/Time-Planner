package com.timeplanner.service;

import com.timeplanner.model.Recipe;
import com.timeplanner.model.User;
import com.timeplanner.repository.RecipeRepositoryInterface;
import com.timeplanner.repository.UserRepositoryInterface;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class RecipeService implements RecipeServiceInterface
{
    private final RecipeRepositoryInterface recipeRepo;
    private final UserRepositoryInterface userRepo;

    @Autowired
    public RecipeService(RecipeRepositoryInterface recipeRepo, UserRepositoryInterface userRepo)
    {
        this.recipeRepo=recipeRepo;
        this.userRepo=userRepo;
    }

    public Recipe addRecipe(Long userId, String title, String ingredients, String preparation, int calories, int protein, int carbs, int fats, boolean is_recipe)
    {
        User user=userRepo.getUserById(userId);
        if (user==null) throw new RuntimeException("User not found!");
        Recipe recipe=new Recipe(user,title,ingredients,preparation,calories,protein,carbs,fats,is_recipe);
        return recipeRepo.addRecipe(recipe);
    }

    public Recipe editTitle(Long userId, Long recipeId, String title)
    {
        Recipe recipe=getRecipe(userId,recipeId);
        recipe.setTitle(title);
        return recipeRepo.editRecipe(recipe);
    }

    public Recipe editIngredients(Long userId, Long recipeId, String ingredients)
    {
        Recipe recipe=getRecipe(userId,recipeId);
        recipe.setIngredients(ingredients);
        return recipeRepo.editRecipe(recipe);
    }

    public Recipe editPreparation(Long userId, Long recipeId, String preparation)
    {
        Recipe recipe=getRecipe(userId,recipeId);
        recipe.setPreparation(preparation);
        return recipeRepo.editRecipe(recipe);
    }

    public Recipe editCalories(Long userId, Long recipeId, int calories)
    {
        Recipe recipe=getRecipe(userId,recipeId);
        recipe.setCalories(calories);
        return recipeRepo.editRecipe(recipe);
    }

    public Recipe editProtein(Long userId, Long recipeId, int protein)
    {
        Recipe recipe=getRecipe(userId,recipeId);
        recipe.setProtein(protein);
        return recipeRepo.editRecipe(recipe);
    }

    public Recipe editCarbs(Long userId, Long recipeId, int carbs)
    {
        Recipe recipe=getRecipe(userId,recipeId);
        recipe.setCarbs(carbs);
        return recipeRepo.editRecipe(recipe);
    }

    public Recipe editFats(Long userId, Long recipeId, int fats)
    {
        Recipe recipe=getRecipe(userId,recipeId);
        recipe.setFats(fats);
        return recipeRepo.editRecipe(recipe);
    }

    public void deleteRecipe(Long userId, Long recipeId)
    {
        Recipe recipe = getRecipe(userId, recipeId);
        recipeRepo.deleteRecipe(recipe);
    }

    public List<Recipe> getRecipesOfUser(Long userId)
    {
        User user=userRepo.getUserById(userId);
        if (user==null) throw new RuntimeException("User not found!");
        else return recipeRepo.getRecipesOfUser(user);
    }

    public List<Recipe> getQuickRecipesOfUser(Long userId)
    {
        User user=userRepo.getUserById(userId);
        if (user==null) throw new RuntimeException("User not found!");
        else return recipeRepo.getQuickRecipesOfUser(user);
    }

    public Recipe getRecipe(Long userId, Long recipeId)
    {
        Recipe recipe=recipeRepo.getRecipeById(recipeId);
        if (recipe==null) throw new RuntimeException("Recipe not found");
        if (recipe.getUser().getId().equals(userId)) return recipe;
        else throw new RuntimeException("Access denied!");
    }
}
