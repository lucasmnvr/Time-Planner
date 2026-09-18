package com.timeplanner.service;

import com.timeplanner.model.Recipe;
import com.timeplanner.model.User;
import com.timeplanner.repository.RecipeRepositoryInterface;
import com.timeplanner.repository.UserRepositoryInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecipeServiceTest
{
    @Mock
    private RecipeRepositoryInterface recipeRepo;
    @Mock
    private UserRepositoryInterface userRepo;
    @InjectMocks
    private RecipeService recipeService;

    private User mockUser;
    private Recipe mockRecipe;
    private final Long USER_ID = 1L;
    private final Long RECIPE_ID = 100L;
    private final String TITLE = "Pui cu orez";

    @BeforeEach
    void setUp()
    {
        mockUser = new User();
        mockUser.setId(USER_ID);
        mockRecipe = new Recipe(mockUser, TITLE, "Pui, Orez", "Fierbe orezul, fa puiul la gratar", 500, 40, 50, 10, true);
        mockRecipe.setId(RECIPE_ID);
    }

    @Test
    void addRecipe_Success_ReturnsNewRecipe()
    {
        when(userRepo.getUserById(USER_ID)).thenReturn(mockUser);
        when(recipeRepo.addRecipe(any(Recipe.class))).thenReturn(mockRecipe);
        Recipe result = recipeService.addRecipe(USER_ID, TITLE, "Pui, Orez", "Preparare", 500, 40, 50, 10, true);
        assertNotNull(result);
        assertEquals(TITLE, result.getTitle());
        verify(recipeRepo, times(1)).addRecipe(any(Recipe.class));
    }

    @Test
    void addRecipe_UserNotFound_ThrowsRuntimeException()
    {
        when(userRepo.getUserById(USER_ID)).thenReturn(null);
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> recipeService.addRecipe(USER_ID, TITLE, "Ingrediente", "Preparare", 100, 10, 10, 10, true));
        assertEquals("User not found!", exception.getMessage());
        verify(recipeRepo, never()).addRecipe(any());
    }

    @Test
    void getRecipe_Success_ReturnsRecipe()
    {
        when(recipeRepo.getRecipeById(RECIPE_ID)).thenReturn(mockRecipe);
        Recipe result = recipeService.getRecipe(USER_ID, RECIPE_ID);
        assertNotNull(result);
        assertEquals(RECIPE_ID, result.getId());
    }

    @Test
    void getRecipe_RecipeNotFound_ThrowsRuntimeException()
    {
        when(recipeRepo.getRecipeById(RECIPE_ID)).thenReturn(null);
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> recipeService.getRecipe(USER_ID, RECIPE_ID));
        assertEquals("Recipe not found", exception.getMessage());
    }

    @Test
    void getRecipe_AccessDenied_ThrowsRuntimeException()
    {
        User hacker = new User();
        hacker.setId(99L);
        mockRecipe.setUser(hacker);
        when(recipeRepo.getRecipeById(RECIPE_ID)).thenReturn(mockRecipe);
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> recipeService.getRecipe(USER_ID, RECIPE_ID));
        assertEquals("Access denied!", exception.getMessage());
    }

    @Test
    void editTitle_Success_UpdatesAndReturnsRecipe()
    {
        String newTitle = "Vita cu Orez";
        when(recipeRepo.getRecipeById(RECIPE_ID)).thenReturn(mockRecipe);
        when(recipeRepo.editRecipe(any(Recipe.class))).thenReturn(mockRecipe);
        Recipe result = recipeService.editTitle(USER_ID, RECIPE_ID, newTitle);
        assertEquals(newTitle, result.getTitle());
        verify(recipeRepo, times(1)).editRecipe(mockRecipe);
    }

    @Test
    void editCalories_Success_UpdatesAndReturnsRecipe()
    {
        int newCalories = 600;
        when(recipeRepo.getRecipeById(RECIPE_ID)).thenReturn(mockRecipe);
        when(recipeRepo.editRecipe(any(Recipe.class))).thenReturn(mockRecipe);
        Recipe result = recipeService.editCalories(USER_ID, RECIPE_ID, newCalories);
        assertEquals(newCalories, result.getCalories());
        verify(recipeRepo, times(1)).editRecipe(mockRecipe);
    }

    @Test
    void deleteRecipe_Success_DeletesRecipe()
    {
        when(recipeRepo.getRecipeById(RECIPE_ID)).thenReturn(mockRecipe);
        recipeService.deleteRecipe(USER_ID, RECIPE_ID);
        verify(recipeRepo, times(1)).deleteRecipe(mockRecipe);
    }

    @Test
    void getRecipesOfUser_Success_ReturnsList()
    {
        when(userRepo.getUserById(USER_ID)).thenReturn(mockUser);
        when(recipeRepo.getRecipesOfUser(mockUser)).thenReturn(Collections.singletonList(mockRecipe));
        List<Recipe> results = recipeService.getRecipesOfUser(USER_ID);
        assertEquals(1, results.size());
        assertEquals(TITLE, results.get(0).getTitle());
    }

    @Test
    void getQuickRecipesOfUser_Success_ReturnsList()
    {
        when(userRepo.getUserById(USER_ID)).thenReturn(mockUser);
        when(recipeRepo.getQuickRecipesOfUser(mockUser)).thenReturn(Collections.singletonList(mockRecipe));
        List<Recipe> results = recipeService.getQuickRecipesOfUser(USER_ID);
        assertEquals(1, results.size());
    }
}