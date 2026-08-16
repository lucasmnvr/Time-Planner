package com.timeplanner.service;

import com.timeplanner.model.Day;
import com.timeplanner.model.Task;

import java.time.LocalTime;
import java.util.List;

public interface TaskServiceInterface
{
    Task addTask(Long userId, Long dayId, LocalTime start, LocalTime end, String description);
    Task editStartTime(Long userId, Long dayId, Long taskId, LocalTime start);
    Task editEndTime(Long userId, Long dayId, Long taskId, LocalTime end);
    Task editDescription(Long userId, Long dayId, Long taskId, String description);
    void deleteTask(Long userId, Long dayId, Long taskId);
    List<Task> getTasksOfDay(Long userId, Long dayId);
    Task getTask(Long userId, Long dayId, Long taskId);
}
