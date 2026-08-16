package com.timeplanner.service;

import com.timeplanner.model.Day;
import com.timeplanner.model.DayMark;
import com.timeplanner.model.User;

import java.time.LocalDate;
import java.util.List;

public interface DayServiceInterface
{
    Day addDay(Long userId, LocalDate date) throws IllegalArgumentException,RuntimeException;
    Day editMark(Long userId, LocalDate date, DayMark mark);
    Day editWeight(Long userId, LocalDate date, Float weight);
    Day editCalories(Long userId, LocalDate date, int calories);
    Day editProtein(Long userId, LocalDate date, int protein);
    Day editCarbs(Long userId, LocalDate date, int carbs);
    Day editFats(Long userId, LocalDate date, int fats);
    Day editSteps(Long userId, LocalDate date, int steps);
    void deleteDay(Long userId, Long dayId);
    List<Day> getDaysOfUser(Long id);
    Day getDay(Long userId, LocalDate date);
}
