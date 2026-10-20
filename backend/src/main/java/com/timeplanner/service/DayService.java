package com.timeplanner.service;

import com.timeplanner.model.Day;
import com.timeplanner.model.DayMark;
import com.timeplanner.model.User;
import com.timeplanner.repository.DayRepository;
import com.timeplanner.repository.DayRepositoryInterface;
import com.timeplanner.repository.UserRepositoryInterface;
import jakarta.persistence.NoResultException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@Transactional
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

    public Day editMark(Long userId, Long dayId, DayMark mark) throws RuntimeException
    {
        Day day=getDayById(userId,dayId);
        day.setMark(mark);
        return dayRepo.editDay(day);
    }

    public Day editWeight(Long userId, Long dayId, Float weight) throws RuntimeException
    {
        Day day=getDayById(userId,dayId);
        day.setWeight(weight);
        return dayRepo.editDay(day);
    }

    public Day editCalories(Long userId, Long dayId, int calories) throws RuntimeException
    {
        Day day=getDayById(userId,dayId);
        day.setCalories(calories);
        return dayRepo.editDay(day);
    }

    public Day editProtein(Long userId, Long dayId, int protein) throws RuntimeException
    {
        Day day=getDayById(userId,dayId);
        day.setProtein(protein);
        return dayRepo.editDay(day);
    }

    public Day editCarbs(Long userId, Long dayId, int carbs) throws RuntimeException
    {
        Day day=getDayById(userId,dayId);
        day.setCarbs(carbs);
        return dayRepo.editDay(day);
    }

    public Day editFats(Long userId, Long dayId, int fats) throws RuntimeException
    {
        Day day=getDayById(userId,dayId);
        day.setFats(fats);
        return dayRepo.editDay(day);
    }

    public Day editSteps(Long userId, Long dayId, int steps) throws RuntimeException
    {
        Day day=getDayById(userId,dayId);
        day.setSteps(steps);
        return dayRepo.editDay(day);
    }

    public Day editNotes(Long userId, Long dayId, String notes) throws RuntimeException
    {
        Day day=getDayById(userId,dayId);
        day.setNotes(notes);
        return dayRepo.editDay(day);
    }

    public Day editMacros(Long userId, Long dayId, int calories, int protein, int carbs, int fats) throws RuntimeException
    {
        Day day=getDayById(userId,dayId);
        day.setCalories(calories);
        day.setProtein(protein);
        day.setCarbs(carbs);
        day.setFats(fats);
        return dayRepo.editDay(day);
    }

    public void deleteDay(Long userId, Long dayId) throws RuntimeException
    {
        Day day=dayRepo.getDayById(dayId);
        if (day==null) throw new RuntimeException("Day not found");
        if (day.getUser().getId().equals(userId)) dayRepo.deleteDay(day);
        else throw new RuntimeException("Access denied!");
    }

    public List<Day> getDaysOfUser(Long id) throws RuntimeException
    {
        User user=userRepo.getUserById(id);
        if (user==null) throw new RuntimeException("User not found!");
        else return dayRepo.getDaysOfUser(user);
    }

    public Day getDay(Long userId, LocalDate date) throws RuntimeException, NoResultException
    {
        User user = userRepo.getUserById(userId);
        if (user == null) throw new RuntimeException("User not found!");
        Optional<Day> d=dayRepo.getDayByDate(date, user);
        if (d.isPresent()) return d.get();
        else throw new RuntimeException("Day not found!");
    }

    public Day getDayById(Long userId, Long dayId) throws RuntimeException
    {
        Day day=dayRepo.getDayById(dayId);
        if (day==null) throw new RuntimeException("Day not found");
        if (day.getUser().getId().equals(userId)) return day;
        else throw new RuntimeException("Access denied!");
    }
}
