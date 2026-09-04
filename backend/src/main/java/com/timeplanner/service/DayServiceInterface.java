package com.timeplanner.service;

import com.timeplanner.model.Day;
import com.timeplanner.model.DayMark;
import com.timeplanner.model.User;
import jakarta.persistence.NoResultException;

import java.time.LocalDate;
import java.util.List;

public interface DayServiceInterface
{
    Day addDay(Long userId, LocalDate date) throws IllegalArgumentException,RuntimeException;
    Day editMark(Long userId, Long dayId, DayMark mark) throws RuntimeException;
    Day editWeight(Long userId, Long dayId, Float weight) throws RuntimeException;
    Day editCalories(Long userId, Long dayId, int calories) throws RuntimeException;
    Day editProtein(Long userId, Long dayId, int protein) throws RuntimeException;
    Day editCarbs(Long userId, Long dayId, int carbs) throws RuntimeException;
    Day editFats(Long userId, Long dayId, int fats) throws RuntimeException;
    Day editSteps(Long userId, Long dayId, int steps) throws RuntimeException;
    Day editNotes(Long userId, Long dayId, String notes) throws RuntimeException;
    Day editMacros(Long userId, Long dayId, int calories, int protein, int carbs, int fats) throws RuntimeException;
    void deleteDay(Long userId, Long dayId) throws RuntimeException;
    List<Day> getDaysOfUser(Long id) throws RuntimeException;
    Day getDay(Long userId, LocalDate date) throws RuntimeException, NoResultException;
    Day getDayById(Long userId, Long dayId) throws RuntimeException;
}
