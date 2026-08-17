package com.timeplanner.service;

import com.timeplanner.model.Day;
import com.timeplanner.model.Task;

import java.time.LocalTime;
import java.util.List;

public interface TaskServiceInterface
{
    Task addTask(Long userId, Long dayId, LocalTime start, LocalTime end, String description) throws IllegalArgumentException, RuntimeException;
    Task editStartTime(Long userId, Long dayId, Long taskId, LocalTime start) throws RuntimeException, IllegalArgumentException;
    Task editEndTime(Long userId, Long dayId, Long taskId, LocalTime end) throws RuntimeException, IllegalArgumentException;
    Task editDescription(Long userId, Long dayId, Long taskId, String description) throws RuntimeException;
    void deleteTask(Long userId, Long dayId, Long taskId) throws RuntimeException;
    List<Task> getTasksOfDay(Long userId, Long dayId);
    Task getTask(Long userId, Long dayId, Long taskId) throws RuntimeException;
}
