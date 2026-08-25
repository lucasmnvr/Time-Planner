package com.timeplanner.repository;

import com.timeplanner.model.Day;
import com.timeplanner.model.User;

import java.time.LocalDate;
import java.util.List;

public interface DayRepositoryInterface
{
    Day addDay(Day day);
    Day editDay(Day day);
    void deleteDay(Day day);
    Day getDayByDate(LocalDate date,User user);
    Day getDayById(Long id);
    List<Day> getDaysOfUser(User user);
}
