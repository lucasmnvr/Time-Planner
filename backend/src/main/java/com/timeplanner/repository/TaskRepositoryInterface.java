package com.timeplanner.repository;

import com.timeplanner.model.Day;
import com.timeplanner.model.Task;

import java.util.List;

public interface TaskRepositoryInterface
{
    Task addTask(Task task);
    Task editTask(Task task);
    void deleteTask(Task task);
    Task getTaskById(Long id);
    List<Task> getTasksOfDay(Day day);
}
