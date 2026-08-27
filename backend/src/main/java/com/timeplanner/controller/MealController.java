package com.timeplanner.controller;

import com.timeplanner.dto.NewMealDTO;
import com.timeplanner.model.Meal;
import com.timeplanner.service.MealServiceInterface;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users/{userId}/days/{dayId}/meals")
@CrossOrigin(origins = "http://localhost:5173")
public class MealController
{
    private final MealServiceInterface mealService;

    @Autowired
    public MealController(MealServiceInterface mealService)
    {
        this.mealService = mealService;
    }

    @PostMapping
    public ResponseEntity<?> addMeal(@PathVariable Long userId, @PathVariable Long dayId, @Valid @RequestBody NewMealDTO dto)
    {
        try
        {
            Meal meal = mealService.addMeal(userId, dayId, dto.recipeId(), dto.servings());
            return new ResponseEntity<>(meal, HttpStatus.CREATED);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{mealId}/recipe")
    public ResponseEntity<?> editRecipe(@PathVariable Long userId, @PathVariable Long dayId, @PathVariable Long mealId, @RequestParam("value") Long recipeId)
    {
        try
        {
            Meal meal = mealService.editRecipe(userId, dayId, mealId, recipeId);
            return new ResponseEntity<>(meal, HttpStatus.OK);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{mealId}/servings")
    public ResponseEntity<?> editServings(@PathVariable Long userId, @PathVariable Long dayId, @PathVariable Long mealId, @RequestParam("value") float servings)
    {
        try
        {
            Meal meal = mealService.editServings(userId, dayId, mealId, servings);
            return new ResponseEntity<>(meal, HttpStatus.OK);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/{mealId}")
    public ResponseEntity<?> deleteMeal(@PathVariable Long userId, @PathVariable Long dayId, @PathVariable Long mealId)
    {
        try
        {
            mealService.deleteMeal(userId, dayId, mealId);
            return new ResponseEntity<>(HttpStatus.OK);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping
    public ResponseEntity<?> getMealsOfDay(@PathVariable Long userId, @PathVariable Long dayId)
    {
        try
        {
            List<Meal> meals = mealService.getMealsOfDay(userId, dayId);
            return new ResponseEntity<>(meals, HttpStatus.OK);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/{mealId}")
    public ResponseEntity<?> getMeal(@PathVariable Long userId, @PathVariable Long dayId, @PathVariable Long mealId)
    {
        try
        {
            Meal meal = mealService.getMeal(userId, dayId, mealId);
            return new ResponseEntity<>(meal, HttpStatus.OK);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }
}
