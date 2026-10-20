package com.timeplanner.service;

import com.timeplanner.model.Day;
import com.timeplanner.model.Recipe;
import com.timeplanner.model.Task;
import com.timeplanner.repository.DayRepositoryInterface;
import com.timeplanner.repository.TaskRepositoryInterface;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.List;

@Service
@Transactional
public class TaskService implements TaskServiceInterface
{
    private final TaskRepositoryInterface taskRepo;
    private final DayRepositoryInterface dayRepo;

    @Autowired
    public TaskService(TaskRepositoryInterface taskRepo, DayRepositoryInterface dayRepo)
    {
        this.taskRepo=taskRepo;
        this.dayRepo=dayRepo;
    }

    public Task addTask(Long userId, Long dayId, LocalTime start, LocalTime end, String description) throws IllegalArgumentException, RuntimeException
    {
        if (start.isAfter(end)) throw new IllegalArgumentException("StartTime cannot be after EndTime!");
        Day day=dayRepo.getDayById(dayId);
        if (day==null) throw new RuntimeException("Day not found!");
        if (day.getUser().getId().equals(userId))
        {
            Task task=new Task(day,start,end,description);
            return taskRepo.addTask(task);
        }
        else throw new RuntimeException("Access denied!");
    }

    public Task editTask(Long userId, Long dayId, Long taskId, LocalTime start, LocalTime end, String description) throws RuntimeException, IllegalArgumentException
    {
        Task task=getTask(userId,dayId,taskId);
        if (start.isAfter(end)) throw new IllegalArgumentException("StartTime cannot be after EndTime!");
        task.setStartTime(start);
        task.setEndTime(end);
        task.setDescription(description);
        return taskRepo.editTask(task);
    }

    public void deleteTask(Long userId, Long dayId, Long taskId) throws RuntimeException
    {
        Task task=getTask(userId, dayId, taskId);
        taskRepo.deleteTask(task);
    }

    public List<Task> getTasksOfDay(Long userId, Long dayId)
    {
        Day day=dayRepo.getDayById(dayId);
        if (day==null) throw new RuntimeException("Day not found!");
        if (day.getUser().getId().equals(userId)) return taskRepo.getTasksOfDay(day);
        else throw new RuntimeException("Access denied!");
    }

    public Task getTask(Long userId, Long dayId, Long taskId) throws RuntimeException
    {
        Task task=taskRepo.getTaskById(taskId);
        if (task==null) throw new RuntimeException("Task not found!");
        if (task.getDay().getId().equals(dayId) && task.getDay().getUser().getId().equals(userId)) return task;
        else throw new RuntimeException("Access denied!");
    }
}
