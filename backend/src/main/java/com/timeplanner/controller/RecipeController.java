package com.timeplanner.controller;

import com.timeplanner.dto.NewRecipeDTO;
import com.timeplanner.dto.RecipeEditDTO;
import com.timeplanner.model.Recipe;
import com.timeplanner.service.RecipeServiceInterface;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users/{userId}/recipes")
@CrossOrigin(origins = "http://localhost:5173")
public class RecipeController
{
    private final RecipeServiceInterface recipeService;

    @Autowired
    public RecipeController(RecipeServiceInterface recipeService)
    {
        this.recipeService = recipeService;
    }

    @PostMapping
    public ResponseEntity<?> addRecipe(@PathVariable Long userId, @Valid @RequestBody NewRecipeDTO dto)
    {
        try
        {
            Recipe recipe = recipeService.addRecipe(userId, dto.title(), dto.ingredients(), dto.preparation(), dto.calories(), dto.protein(), dto.carbs(), dto.fats(), dto.is_recipe());
            return new ResponseEntity<>(recipe, HttpStatus.CREATED);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{recipeId}/title")
    public ResponseEntity<?> editTitle(@PathVariable Long userId, @PathVariable Long recipeId, @RequestBody RecipeEditDTO dto)
    {
        try
        {
            Recipe recipe = recipeService.editTitle(userId, recipeId, dto.value());
            return new ResponseEntity<>(recipe, HttpStatus.OK);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{recipeId}/ingredients")
    public ResponseEntity<?> editIngredients(@PathVariable Long userId, @PathVariable Long recipeId, @RequestBody RecipeEditDTO dto)
    {
        try
        {
            Recipe recipe = recipeService.editIngredients(userId, recipeId, dto.value());
            return new ResponseEntity<>(recipe, HttpStatus.OK);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{recipeId}/preparation")
    public ResponseEntity<?> editPreparation(@PathVariable Long userId, @PathVariable Long recipeId, @RequestBody RecipeEditDTO dto)
    {
        try
        {
            Recipe recipe = recipeService.editPreparation(userId, recipeId, dto.value());
            return new ResponseEntity<>(recipe, HttpStatus.OK);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{recipeId}/calories")
    public ResponseEntity<?> editCalories(@PathVariable Long userId, @PathVariable Long recipeId, @RequestParam("value") int calories)
    {
        try
        {
            Recipe recipe = recipeService.editCalories(userId, recipeId, calories);
            return new ResponseEntity<>(recipe, HttpStatus.OK);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{recipeId}/protein")
    public ResponseEntity<?> editProtein(@PathVariable Long userId, @PathVariable Long recipeId, @RequestParam("value") int protein)
    {
        try
        {
            Recipe recipe = recipeService.editProtein(userId, recipeId, protein);
            return new ResponseEntity<>(recipe, HttpStatus.OK);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{recipeId}/carbs")
    public ResponseEntity<?> editCarbs(@PathVariable Long userId, @PathVariable Long recipeId, @RequestParam("value") int carbs)
    {
        try
        {
            Recipe recipe = recipeService.editCarbs(userId, recipeId, carbs);
            return new ResponseEntity<>(recipe, HttpStatus.OK);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{recipeId}/fats")
    public ResponseEntity<?> editFats(@PathVariable Long userId, @PathVariable Long recipeId, @RequestParam("value") int fats)
    {
        try
        {
            Recipe recipe = recipeService.editFats(userId, recipeId, fats);
            return new ResponseEntity<>(recipe, HttpStatus.OK);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/{recipeId}")
    public ResponseEntity<?> deleteRecipe(@PathVariable Long userId, @PathVariable Long recipeId)
    {
        try
        {
            recipeService.deleteRecipe(userId, recipeId);
            return new ResponseEntity<>(HttpStatus.OK);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping
    public ResponseEntity<?> getRecipesOfUser(@PathVariable Long userId)
    {
        try
        {
            List<Recipe> recipes = recipeService.getRecipesOfUser(userId);
            return new ResponseEntity<>(recipes, HttpStatus.OK);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/quick")
    public ResponseEntity<?> getQuickRecipesOfUser(@PathVariable Long userId)
    {
        try
        {
            List<Recipe> recipes = recipeService.getQuickRecipesOfUser(userId);
            return new ResponseEntity<>(recipes, HttpStatus.OK);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/{recipeId}")
    public ResponseEntity<?> getRecipe(@PathVariable Long userId, @PathVariable Long recipeId)
    {
        try
        {
            Recipe recipe = recipeService.getRecipe(userId, recipeId);
            return new ResponseEntity<>(recipe, HttpStatus.OK);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }
}
