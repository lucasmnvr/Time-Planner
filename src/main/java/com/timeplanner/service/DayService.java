package com.timeplanner.service;

import com.timeplanner.model.Day;
import com.timeplanner.model.DayMark;
import com.timeplanner.model.User;
import com.timeplanner.repository.DayRepository;
import com.timeplanner.repository.DayRepositoryInterface;
import com.timeplanner.repository.UserRepositoryInterface;
import jakarta.persistence.NoResultException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Service
public class DayService implements DayServiceInterface
{
    private final DayRepositoryInterface dayRepo;
    private final UserRepositoryInterface userRepo;

    @Autowired
    public DayService(DayRepositoryInterface dayRepo, UserRepositoryInterface userRepo)
    {
        this.dayRepo=dayRepo;
        this.userRepo=userRepo;
    }

    public Day addDay(Long userId, LocalDate localDate) throws IllegalArgumentException, RuntimeException
    {
        User user=userRepo.getUserById(userId);
        if (user==null) throw new RuntimeException("User not found!");
        Day day=new Day(user,localDate);
        Day aux=dayRepo.addDay(day);
        if (aux.getId()!=null) return aux;
        else throw new IllegalArgumentException("This day already exists for user");
    }

    public Day editMark(Long userId, LocalDate date, DayMark mark)
    {
        Day day=getDay(userId,date);
        day.setMark(mark);
        return dayRepo.editDay(day);
    }

    public Day editWeight(Long userId, LocalDate date, Float weight)
    {
        Day day=getDay(userId,date);
        day.setWeight(weight);
        return dayRepo.editDay(day);
    }

    public Day editCalories(Long userId, LocalDate date, int calories)
    {
        Day day=getDay(userId,date);
        day.setCalories(calories);
        return dayRepo.editDay(day);
    }

    public Day editProtein(Long userId, LocalDate date, int protein)
    {
        Day day=getDay(userId,date);
        day.setProtein(protein);
        return dayRepo.editDay(day);
    }

    public Day editCarbs(Long userId, LocalDate date, int carbs)
    {
        Day day=getDay(userId,date);
        day.setCarbs(carbs);
        return dayRepo.editDay(day);
    }

    public Day editFats(Long userId, LocalDate date, int fats)
    {
        Day day=getDay(userId,date);
        day.setFats(fats);
        return dayRepo.editDay(day);
    }

    public Day editSteps(Long userId, LocalDate date, int steps)
    {
        Day day=getDay(userId,date);
        day.setSteps(steps);
        return dayRepo.editDay(day);
    }

    public void deleteDay(Long userId, Long dayId)
    {
        Day day=dayRepo.getDayById(dayId);
        if (day==null) throw new RuntimeException("Day not found");
        if (day.getUser().getId().equals(userId)) dayRepo.deleteDay(day);
        else throw new RuntimeException("Access denied!");
    }

    public List<Day> getDaysOfUser(Long id)
    {
        User user=userRepo.getUserById(id);
        if (user==null) throw new RuntimeException("User not found!");
        else return dayRepo.getDaysOfUser(user);
    }

    public Day getDay(Long userId, LocalDate date) {
        User user = userRepo.getUserById(userId);
        if (user == null) throw new RuntimeException("User not found!");
        try
        {
            return dayRepo.getDayByDate(date, user);
        }
        catch (NoResultException e)
        {
            throw new RuntimeException("Day does not exist");
        }
    }
}
