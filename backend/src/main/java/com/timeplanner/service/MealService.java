package com.timeplanner.service;

import com.timeplanner.model.Day;
import com.timeplanner.model.Meal;
import com.timeplanner.model.Recipe;
import com.timeplanner.model.Task;
import com.timeplanner.repository.DayRepositoryInterface;
import com.timeplanner.repository.MealRepositoryInterface;
import com.timeplanner.repository.RecipeRepositoryInterface;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class MealService implements MealServiceInterface
{
    private MealRepositoryInterface mealRepo;
    private DayRepositoryInterface dayRepo;
    private RecipeRepositoryInterface recipeRepo;

    @Autowired
    public MealService(MealRepositoryInterface mealRepo, DayRepositoryInterface dayRepo, RecipeRepositoryInterface recipeRepo)
    {
        this.mealRepo=mealRepo;
        this.dayRepo=dayRepo;
        this.recipeRepo=recipeRepo;
    }

    public Meal addMeal(Long userId, Long dayId, Long recipeId, float servings)
    {
        Day day=dayRepo.getDayById(dayId);
        if (day==null) throw new RuntimeException("Day not found!");
        if (day.getUser().getId().equals(userId))
        {
            Recipe recipe=recipeRepo.getRecipeById(recipeId);
            if (recipe == null) throw new RuntimeException("Recipe not found!");
            if (!recipe.getUser().getId().equals(userId))
            {
                throw new RuntimeException("Access denied!");
            }
            Meal meal = new Meal(day, recipe, servings);
            return mealRepo.addMeal(meal);
        }
        else throw new RuntimeException("Access denied!");
    }

    public Meal editRecipe(Long userId, Long dayId, Long mealId, Long recipeId)
    {
        Meal meal=getMeal(userId,dayId,mealId);
        Recipe recipe=recipeRepo.getRecipeById(recipeId);
        if (recipe == null) throw new RuntimeException("Recipe not found!");
        if (!recipe.getUser().getId().equals(userId))
        {
            throw new RuntimeException("Access denied!");
        }
        meal.setRecipe(recipe);
        return mealRepo.editMeal(meal);
    }

    public Meal editServings(Long userId, Long dayId, Long mealId, float servings)
    {
        Meal meal=getMeal(userId,dayId,mealId);
        meal.setServings(servings);
        return mealRepo.editMeal(meal);
    }

    public void deleteMeal(Long userId, Long dayId, Long mealId)
    {
        Meal meal=getMeal(userId,dayId,mealId);
        mealRepo.deleteMeal(meal);
    }

    public List<Meal> getMealsOfDay(Long userId, Long dayId)
    {
        Day day=dayRepo.getDayById(dayId);
        if (day==null) throw new RuntimeException("Day not found!");
        if (day.getUser().getId().equals(userId))
        {
            return mealRepo.getMealsOfDay(day);
        }
        else throw new RuntimeException("Access denied!");
    }

    public Meal getMeal(Long userId, Long dayId, Long mealId)
    {
        Meal meal=mealRepo.getMealById(mealId);
        if (meal==null) throw new RuntimeException("Meal not found!");
        if (meal.getDay().getId().equals(dayId) && meal.getDay().getUser().getId().equals(userId)) return meal;
        else throw new RuntimeException("Access denied!");
    }
}
