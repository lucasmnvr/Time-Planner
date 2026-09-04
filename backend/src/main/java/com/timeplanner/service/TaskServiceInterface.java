package com.timeplanner.service;

import com.timeplanner.model.Day;
import com.timeplanner.model.Task;

import java.time.LocalTime;
import java.util.List;

public interface TaskServiceInterface
{
    Task addTask(Long userId, Long dayId, LocalTime start, LocalTime end, String description) throws IllegalArgumentException, RuntimeException;
    Task editTask(Long userId, Long dayId, Long taskId, LocalTime start, LocalTime end, String description) throws RuntimeException, IllegalArgumentException;
    void deleteTask(Long userId, Long dayId, Long taskId) throws RuntimeException;
    List<Task> getTasksOfDay(Long userId, Long dayId);
    Task getTask(Long userId, Long dayId, Long taskId) throws RuntimeException;
}
