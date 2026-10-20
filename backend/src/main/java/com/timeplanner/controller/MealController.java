package com.timeplanner.controller;

import com.timeplanner.dto.NewMealDTO;
import com.timeplanner.model.Meal;
import com.timeplanner.service.MealServiceInterface;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users/{userId}/days/{dayId}/meals")
public class MealController
{
    private final MealServiceInterface mealService;

    @Autowired
    public MealController(MealServiceInterface mealService)
    {
        this.mealService = mealService;
    }

    @PostMapping
    public ResponseEntity<?> addMeal(@PathVariable Long userId, @PathVariable Long dayId, @Valid @RequestBody NewMealDTO dto, Authentication authentication)
    {
        Long loggedInUserId = Long.parseLong(authentication.getName());
        if (!loggedInUserId.equals(userId))
        {
            return new ResponseEntity<>("Access denied!", HttpStatus.FORBIDDEN);
        }
        Meal meal = mealService.addMeal(userId, dayId, dto.recipeId(), dto.servings());
        return new ResponseEntity<>(meal, HttpStatus.CREATED);
    }

    @PutMapping("/{mealId}/recipe")
    public ResponseEntity<?> editRecipe(@PathVariable Long userId, @PathVariable Long dayId, @PathVariable Long mealId, @RequestParam("value") Long recipeId, Authentication authentication)
    {
        Long loggedInUserId = Long.parseLong(authentication.getName());
        if (!loggedInUserId.equals(userId))
        {
            return new ResponseEntity<>("Access denied!", HttpStatus.FORBIDDEN);
        }
        Meal meal = mealService.editRecipe(userId, dayId, mealId, recipeId);
        return new ResponseEntity<>(meal, HttpStatus.OK);
    }

    @PutMapping("/{mealId}/servings")
    public ResponseEntity<?> editServings(@PathVariable Long userId, @PathVariable Long dayId, @PathVariable Long mealId, @RequestParam("value") float servings, Authentication authentication)
    {
        Long loggedInUserId = Long.parseLong(authentication.getName());
        if (!loggedInUserId.equals(userId))
        {
            return new ResponseEntity<>("Access denied!", HttpStatus.FORBIDDEN);
        }
        Meal meal = mealService.editServings(userId, dayId, mealId, servings);
        return new ResponseEntity<>(meal, HttpStatus.OK);
    }

    @DeleteMapping("/{mealId}")
    public ResponseEntity<?> deleteMeal(@PathVariable Long userId, @PathVariable Long dayId, @PathVariable Long mealId, Authentication authentication)
    {
        Long loggedInUserId = Long.parseLong(authentication.getName());
        if (!loggedInUserId.equals(userId))
        {
            return new ResponseEntity<>("Access denied!", HttpStatus.FORBIDDEN);
        }
        mealService.deleteMeal(userId, dayId, mealId);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<?> getMealsOfDay(@PathVariable Long userId, @PathVariable Long dayId, Authentication authentication)
    {
        Long loggedInUserId = Long.parseLong(authentication.getName());
        if (!loggedInUserId.equals(userId))
        {
            return new ResponseEntity<>("Access denied!", HttpStatus.FORBIDDEN);
        }
        List<Meal> meals = mealService.getMealsOfDay(userId, dayId);
        return new ResponseEntity<>(meals, HttpStatus.OK);
    }

    @GetMapping("/{mealId}")
    public ResponseEntity<?> getMeal(@PathVariable Long userId, @PathVariable Long dayId, @PathVariable Long mealId, Authentication authentication)
    {
        Long loggedInUserId = Long.parseLong(authentication.getName());
        if (!loggedInUserId.equals(userId))
        {
            return new ResponseEntity<>("Access denied!", HttpStatus.FORBIDDEN);
        }
        Meal meal = mealService.getMeal(userId, dayId, mealId);
        return new ResponseEntity<>(meal, HttpStatus.OK);
    }
}
