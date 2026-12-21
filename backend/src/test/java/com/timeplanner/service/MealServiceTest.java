package com.timeplanner.service;

import com.timeplanner.model.Day;
import com.timeplanner.model.Meal;
import com.timeplanner.model.Recipe;
import com.timeplanner.model.User;
import com.timeplanner.repository.DayRepositoryInterface;
import com.timeplanner.repository.MealRepositoryInterface;
import com.timeplanner.repository.RecipeRepositoryInterface;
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
class MealServiceTest
{
    @Mock
    private MealRepositoryInterface mealRepo;
    @Mock
    private DayRepositoryInterface dayRepo;
    @Mock
    private RecipeRepositoryInterface recipeRepo;
    @InjectMocks
    private MealService mealService;

    private User mockUser;
    private Day mockDay;
    private Recipe mockRecipe;
    private Meal mockMeal;

    private final Long USER_ID = 1L;
    private final Long DAY_ID = 10L;
    private final Long RECIPE_ID = 100L;
    private final Long MEAL_ID = 1000L;
    private final float SERVINGS = 2.5f;

    @BeforeEach
    void setUp()
    {
        mockUser = new User();
        mockUser.setId(USER_ID);
        mockDay = new Day();
        mockDay.setId(DAY_ID);
        mockDay.setUser(mockUser);
        mockRecipe = new Recipe();
        mockRecipe.setId(RECIPE_ID);
        mockRecipe.setUser(mockUser);
        mockMeal = new Meal(mockDay, mockRecipe, SERVINGS);
        mockMeal.setId(MEAL_ID);
    }

    @Test
    void addMeal_Success_ReturnsNewMeal()
    {
        when(dayRepo.getDayById(DAY_ID)).thenReturn(mockDay);
        when(recipeRepo.getRecipeById(RECIPE_ID)).thenReturn(mockRecipe);
        when(mealRepo.addMeal(any(Meal.class))).thenReturn(mockMeal);
        Meal result = mealService.addMeal(USER_ID, DAY_ID, RECIPE_ID, SERVINGS);
        assertNotNull(result);
        assertEquals(SERVINGS, result.getServings());
        verify(mealRepo, times(1)).addMeal(any(Meal.class));
    }

    @Test
    void addMeal_DayNotFound_ThrowsRuntimeException()
    {
        when(dayRepo.getDayById(DAY_ID)).thenReturn(null);
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> mealService.addMeal(USER_ID, DAY_ID, RECIPE_ID, SERVINGS));
        assertEquals("Day not found!", exception.getMessage());
        verify(mealRepo, never()).addMeal(any());
    }

    @Test
    void addMeal_AccessDenied_ThrowsRuntimeException()
    {
        User hacker = new User();
        hacker.setId(99L);
        mockDay.setUser(hacker);
        when(dayRepo.getDayById(DAY_ID)).thenReturn(mockDay);
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> mealService.addMeal(USER_ID, DAY_ID, RECIPE_ID, SERVINGS));
        assertEquals("Access denied!", exception.getMessage());
        verify(mealRepo, never()).addMeal(any());
    }

    @Test
    void addMeal_RecipeNotFound_ThrowsRuntimeException()
    {
        when(dayRepo.getDayById(DAY_ID)).thenReturn(mockDay);
        when(recipeRepo.getRecipeById(RECIPE_ID)).thenReturn(null);
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> mealService.addMeal(USER_ID, DAY_ID, RECIPE_ID, SERVINGS));
        assertEquals("Recipe not found!", exception.getMessage());
        verify(mealRepo, never()).addMeal(any());
    }

    @Test
    void getMeal_Success_ReturnsMeal()
    {
        when(mealRepo.getMealById(MEAL_ID)).thenReturn(mockMeal);
        Meal result = mealService.getMeal(USER_ID, DAY_ID, MEAL_ID);
        assertNotNull(result);
        assertEquals(MEAL_ID, result.getId());
    }

    @Test
    void getMeal_MealNotFound_ThrowsRuntimeException()
    {
        when(mealRepo.getMealById(MEAL_ID)).thenReturn(null);
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> mealService.getMeal(USER_ID, DAY_ID, MEAL_ID));
        assertEquals("Meal not found!", exception.getMessage());
    }

    @Test
    void getMeal_AccessDeniedWrongDay_ThrowsRuntimeException()
    {
        Day anotherDay = new Day();
        anotherDay.setId(99L);
        anotherDay.setUser(mockUser);
        mockMeal.setDay(anotherDay);
        when(mealRepo.getMealById(MEAL_ID)).thenReturn(mockMeal);
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> mealService.getMeal(USER_ID, DAY_ID, MEAL_ID));
        assertEquals("Access denied!", exception.getMessage());
    }

    @Test
    void getMeal_AccessDeniedWrongUser_ThrowsRuntimeException()
    {
        User altUser = new User();
        altUser.setId(99L);
        mockDay.setUser(altUser);
        when(mealRepo.getMealById(MEAL_ID)).thenReturn(mockMeal);
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> mealService.getMeal(USER_ID, DAY_ID, MEAL_ID));
        assertEquals("Access denied!", exception.getMessage());
    }

    @Test
    void editRecipe_Success_UpdatesAndReturnsMeal()
    {
        Recipe newRecipe = new Recipe();
        newRecipe.setId(999L);
        newRecipe.setUser(mockUser);
        when(mealRepo.getMealById(MEAL_ID)).thenReturn(mockMeal);
        when(recipeRepo.getRecipeById(999L)).thenReturn(newRecipe);
        when(mealRepo.editMeal(any(Meal.class))).thenReturn(mockMeal);
        Meal result = mealService.editRecipe(USER_ID, DAY_ID, MEAL_ID, 999L);
        assertEquals(999L, result.getRecipe().getId());
        verify(mealRepo, times(1)).editMeal(mockMeal);
    }

    @Test
    void editRecipe_RecipeNotFound_ThrowsRuntimeException()
    {
        when(mealRepo.getMealById(MEAL_ID)).thenReturn(mockMeal);
        when(recipeRepo.getRecipeById(999L)).thenReturn(null);
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> mealService.editRecipe(USER_ID, DAY_ID, MEAL_ID, 999L));
        assertEquals("Recipe not found!", exception.getMessage());
        verify(mealRepo, never()).editMeal(any());
    }

    @Test
    void editServings_Success_UpdatesAndReturnsMeal()
    {
        float newServings = 3.0f;
        when(mealRepo.getMealById(MEAL_ID)).thenReturn(mockMeal);
        when(mealRepo.editMeal(any(Meal.class))).thenReturn(mockMeal);
        Meal result = mealService.editServings(USER_ID, DAY_ID, MEAL_ID, newServings);
        assertEquals(newServings, result.getServings());
        verify(mealRepo, times(1)).editMeal(mockMeal);
    }

    @Test
    void deleteMeal_Success_DeletesMeal()
    {
        when(mealRepo.getMealById(MEAL_ID)).thenReturn(mockMeal);
        mealService.deleteMeal(USER_ID, DAY_ID, MEAL_ID);
        verify(mealRepo, times(1)).deleteMeal(mockMeal);
    }

    @Test
    void getMealsOfDay_Success_ReturnsList()
    {
        when(dayRepo.getDayById(DAY_ID)).thenReturn(mockDay);
        when(mealRepo.getMealsOfDay(mockDay)).thenReturn(Collections.singletonList(mockMeal));
        List<Meal> results = mealService.getMealsOfDay(USER_ID, DAY_ID);
        assertEquals(1, results.size());
        assertEquals(MEAL_ID, results.get(0).getId());
    }

    @Test
    void getMealsOfDay_DayNotFound_ThrowsRuntimeException()
    {
        when(dayRepo.getDayById(DAY_ID)).thenReturn(null);
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> mealService.getMealsOfDay(USER_ID, DAY_ID));
        assertEquals("Day not found!", exception.getMessage());
    }
}
