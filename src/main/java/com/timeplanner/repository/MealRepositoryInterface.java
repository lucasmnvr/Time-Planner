package com.timeplanner.repository;

import com.timeplanner.model.Day;
import com.timeplanner.model.Meal;

import java.util.List;

public interface MealRepositoryInterface
{
    Meal addMeal(Meal meal);
    Meal editMeal(Meal meal);
    void deleteMeal(Meal meal);
    Meal getMealById(Long id);
    List<Meal> getMealsOfDay(Day day);
}
