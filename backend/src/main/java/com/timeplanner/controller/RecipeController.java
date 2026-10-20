package com.timeplanner.controller;

import com.timeplanner.dto.NewRecipeDTO;
import com.timeplanner.dto.RecipeEditDTO;
import com.timeplanner.model.Recipe;
import com.timeplanner.service.RecipeServiceInterface;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users/{userId}/recipes")
public class RecipeController
{
    private final RecipeServiceInterface recipeService;

    @Autowired
    public RecipeController(RecipeServiceInterface recipeService)
    {
        this.recipeService = recipeService;
    }

    @PostMapping
    public ResponseEntity<?> addRecipe(@PathVariable Long userId, @Valid @RequestBody NewRecipeDTO dto, Authentication authentication)
    {
        Long loggedInUserId = Long.parseLong(authentication.getName());
        if (!loggedInUserId.equals(userId))
        {
            return new ResponseEntity<>("Access denied!", HttpStatus.FORBIDDEN);
        }
        Recipe recipe = recipeService.addRecipe(userId, dto.title(), dto.ingredients(), dto.preparation(), dto.calories(), dto.protein(), dto.carbs(), dto.fats(), dto.isRecipe());
        return new ResponseEntity<>(recipe, HttpStatus.CREATED);
    }

    @PutMapping("/{recipeId}/title")
    public ResponseEntity<?> editTitle(@PathVariable Long userId, @PathVariable Long recipeId, @Valid @RequestBody RecipeEditDTO dto, Authentication authentication)
    {
        Long loggedInUserId = Long.parseLong(authentication.getName());
        if (!loggedInUserId.equals(userId))
        {
            return new ResponseEntity<>("Access denied!", HttpStatus.FORBIDDEN);
        }
        Recipe recipe = recipeService.editTitle(userId, recipeId, dto.value());
        return new ResponseEntity<>(recipe, HttpStatus.OK);
    }

    @PutMapping("/{recipeId}/ingredients")
    public ResponseEntity<?> editIngredients(@PathVariable Long userId, @PathVariable Long recipeId, @Valid @RequestBody RecipeEditDTO dto, Authentication authentication)
    {
        Long loggedInUserId = Long.parseLong(authentication.getName());
        if (!loggedInUserId.equals(userId))
        {
            return new ResponseEntity<>("Access denied!", HttpStatus.FORBIDDEN);
        }
        Recipe recipe = recipeService.editIngredients(userId, recipeId, dto.value());
        return new ResponseEntity<>(recipe, HttpStatus.OK);
    }

    @PutMapping("/{recipeId}/preparation")
    public ResponseEntity<?> editPreparation(@PathVariable Long userId, @PathVariable Long recipeId, @Valid @RequestBody RecipeEditDTO dto, Authentication authentication)
    {
        Long loggedInUserId = Long.parseLong(authentication.getName());
        if (!loggedInUserId.equals(userId))
        {
            return new ResponseEntity<>("Access denied!", HttpStatus.FORBIDDEN);
        }
        Recipe recipe = recipeService.editPreparation(userId, recipeId, dto.value());
        return new ResponseEntity<>(recipe, HttpStatus.OK);
    }

    @PutMapping("/{recipeId}/calories")
    public ResponseEntity<?> editCalories(@PathVariable Long userId, @PathVariable Long recipeId, @RequestParam("value") int calories, Authentication authentication)
    {
        Long loggedInUserId = Long.parseLong(authentication.getName());
        if (!loggedInUserId.equals(userId))
        {
            return new ResponseEntity<>("Access denied!", HttpStatus.FORBIDDEN);
        }
        Recipe recipe = recipeService.editCalories(userId, recipeId, calories);
        return new ResponseEntity<>(recipe, HttpStatus.OK);
    }

    @PutMapping("/{recipeId}/protein")
    public ResponseEntity<?> editProtein(@PathVariable Long userId, @PathVariable Long recipeId, @RequestParam("value") int protein, Authentication authentication)
    {
        Long loggedInUserId = Long.parseLong(authentication.getName());
        if (!loggedInUserId.equals(userId))
        {
            return new ResponseEntity<>("Access denied!", HttpStatus.FORBIDDEN);
        }
        Recipe recipe = recipeService.editProtein(userId, recipeId, protein);
        return new ResponseEntity<>(recipe, HttpStatus.OK);
    }

    @PutMapping("/{recipeId}/carbs")
    public ResponseEntity<?> editCarbs(@PathVariable Long userId, @PathVariable Long recipeId, @RequestParam("value") int carbs, Authentication authentication)
    {
        Long loggedInUserId = Long.parseLong(authentication.getName());
        if (!loggedInUserId.equals(userId))
        {
            return new ResponseEntity<>("Access denied!", HttpStatus.FORBIDDEN);
        }
        Recipe recipe = recipeService.editCarbs(userId, recipeId, carbs);
        return new ResponseEntity<>(recipe, HttpStatus.OK);
    }

    @PutMapping("/{recipeId}/fats")
    public ResponseEntity<?> editFats(@PathVariable Long userId, @PathVariable Long recipeId, @RequestParam("value") int fats, Authentication authentication)
    {
        Long loggedInUserId = Long.parseLong(authentication.getName());
        if (!loggedInUserId.equals(userId))
        {
            return new ResponseEntity<>("Access denied!", HttpStatus.FORBIDDEN);
        }
        Recipe recipe = recipeService.editFats(userId, recipeId, fats);
        return new ResponseEntity<>(recipe, HttpStatus.OK);
    }

    @DeleteMapping("/{recipeId}")
    public ResponseEntity<?> deleteRecipe(@PathVariable Long userId, @PathVariable Long recipeId, Authentication authentication)
    {
        Long loggedInUserId = Long.parseLong(authentication.getName());
        if (!loggedInUserId.equals(userId))
        {
            return new ResponseEntity<>("Access denied!", HttpStatus.FORBIDDEN);
        }
        recipeService.deleteRecipe(userId, recipeId);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<?> getRecipesOfUser(@PathVariable Long userId, Authentication authentication)
    {
        Long loggedInUserId = Long.parseLong(authentication.getName());
        if (!loggedInUserId.equals(userId))
        {
            return new ResponseEntity<>("Access denied!", HttpStatus.FORBIDDEN);
        }
        List<Recipe> recipes = recipeService.getRecipesOfUser(userId);
        return new ResponseEntity<>(recipes, HttpStatus.OK);
    }

    @GetMapping("/quick")
    public ResponseEntity<?> getQuickRecipesOfUser(@PathVariable Long userId, Authentication authentication)
    {
        Long loggedInUserId = Long.parseLong(authentication.getName());
        if (!loggedInUserId.equals(userId))
        {
            return new ResponseEntity<>("Access denied!", HttpStatus.FORBIDDEN);
        }
        List<Recipe> recipes = recipeService.getQuickRecipesOfUser(userId);
        return new ResponseEntity<>(recipes, HttpStatus.OK);
    }

    @GetMapping("/{recipeId}")
    public ResponseEntity<?> getRecipe(@PathVariable Long userId, @PathVariable Long recipeId, Authentication authentication)
    {
        Long loggedInUserId = Long.parseLong(authentication.getName());
        if (!loggedInUserId.equals(userId))
        {
            return new ResponseEntity<>("Access denied!", HttpStatus.FORBIDDEN);
        }
        Recipe recipe = recipeService.getRecipe(userId, recipeId);
        return new ResponseEntity<>(recipe, HttpStatus.OK);
    }
}
