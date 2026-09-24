package com.timeplanner.service;

import com.timeplanner.model.Day;
import com.timeplanner.model.Task;
import com.timeplanner.model.User;
import com.timeplanner.repository.DayRepositoryInterface;
import com.timeplanner.repository.TaskRepositoryInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest
{

    @Mock
    private TaskRepositoryInterface taskRepo;
    @Mock
    private DayRepositoryInterface dayRepo;
    @InjectMocks
    private TaskService taskService;

    private User mockUser;
    private Day mockDay;
    private Task mockTask;
    private final Long USER_ID = 1L;
    private final Long DAY_ID = 10L;
    private final Long TASK_ID = 100L;
    private final LocalTime START_TIME = LocalTime.of(9, 0);
    private final LocalTime END_TIME = LocalTime.of(10, 0);
    private final String DESCRIPTION = "Antrenament";

    @BeforeEach
    void setUp()
    {
        mockUser = new User();
        mockUser.setId(USER_ID);
        mockDay = new Day();
        mockDay.setId(DAY_ID);
        mockDay.setUser(mockUser);
        mockTask = new Task(mockDay, START_TIME, END_TIME, DESCRIPTION);
        mockTask.setId(TASK_ID);
    }

    @Test
    void addTask_Success_ReturnsNewTask()
    {
        when(dayRepo.getDayById(DAY_ID)).thenReturn(mockDay);
        when(taskRepo.addTask(any(Task.class))).thenReturn(mockTask);
        Task result = taskService.addTask(USER_ID, DAY_ID, START_TIME, END_TIME, DESCRIPTION);
        assertNotNull(result);
        assertEquals(DESCRIPTION, result.getDescription());
        verify(taskRepo, times(1)).addTask(any(Task.class));
    }

    @Test
    void addTask_StartTimeAfterEndTime_ThrowsIllegalArgumentException()
    {
        LocalTime invalidStart = LocalTime.of(11, 0);
        LocalTime invalidEnd = LocalTime.of(10, 0);
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> taskService.addTask(USER_ID, DAY_ID, invalidStart, invalidEnd, DESCRIPTION));
        assertEquals("StartTime cannot be after EndTime!", exception.getMessage());
        verify(dayRepo, never()).getDayById(any());
    }

    @Test
    void addTask_DayNotFound_ThrowsRuntimeException()
    {
        when(dayRepo.getDayById(DAY_ID)).thenReturn(null);
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> taskService.addTask(USER_ID, DAY_ID, START_TIME, END_TIME, DESCRIPTION));
        assertEquals("Day not found!", exception.getMessage());
    }

    @Test
    void addTask_AccessDenied_ThrowsRuntimeException()
    {
        User hacker = new User();
        hacker.setId(99L);
        mockDay.setUser(hacker);
        when(dayRepo.getDayById(DAY_ID)).thenReturn(mockDay);
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> taskService.addTask(USER_ID, DAY_ID, START_TIME, END_TIME, DESCRIPTION));
        assertEquals("Access denied!", exception.getMessage());
    }

    @Test
    void getTask_Success_ReturnsTask()
    {
        when(taskRepo.getTaskById(TASK_ID)).thenReturn(mockTask);
        Task result = taskService.getTask(USER_ID, DAY_ID, TASK_ID);
        assertNotNull(result);
        assertEquals(TASK_ID, result.getId());
    }

    @Test
    void getTask_TaskNotFound_ThrowsRuntimeException()
    {
        when(taskRepo.getTaskById(TASK_ID)).thenReturn(null);
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> taskService.getTask(USER_ID, DAY_ID, TASK_ID));
        assertEquals("Task not found!", exception.getMessage());
    }

    @Test
    void getTask_AccessDeniedWrongDay_ThrowsRuntimeException()
    {
        Day anotherDay = new Day();
        anotherDay.setId(99L);
        anotherDay.setUser(mockUser);
        mockTask.setDay(anotherDay);
        when(taskRepo.getTaskById(TASK_ID)).thenReturn(mockTask);
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> taskService.getTask(USER_ID, DAY_ID, TASK_ID));
        assertEquals("Access denied!", exception.getMessage());
    }

    @Test
    void editTask_Success_UpdatesAndReturnsTask()
    {
        LocalTime newStart = LocalTime.of(14, 0);
        LocalTime newEnd = LocalTime.of(15, 0);
        String newDescription = "Afternoon Workout";
        when(taskRepo.getTaskById(TASK_ID)).thenReturn(mockTask);
        when(taskRepo.editTask(any(Task.class))).thenReturn(mockTask);
        Task result = taskService.editTask(USER_ID, DAY_ID, TASK_ID, newStart, newEnd, newDescription);
        assertEquals(newStart, result.getStartTime());
        assertEquals(newDescription, result.getDescription());
        verify(taskRepo, times(1)).editTask(mockTask);
    }

    @Test
    void editTask_StartTimeAfterEndTime_ThrowsIllegalArgumentException()
    {
        when(taskRepo.getTaskById(TASK_ID)).thenReturn(mockTask);
        LocalTime invalidStart = LocalTime.of(15, 0);
        LocalTime invalidEnd = LocalTime.of(14, 0);
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> taskService.editTask(USER_ID, DAY_ID, TASK_ID, invalidStart, invalidEnd, "Test"));
        assertEquals("StartTime cannot be after EndTime!", exception.getMessage());
        verify(taskRepo, never()).editTask(any());
    }

    @Test
    void deleteTask_Success_DeletesTask()
    {
        when(taskRepo.getTaskById(TASK_ID)).thenReturn(mockTask);
        taskService.deleteTask(USER_ID, DAY_ID, TASK_ID);
        verify(taskRepo, times(1)).deleteTask(mockTask);
    }

    @Test
    void getTasksOfDay_Success_ReturnsList()
    {
        when(dayRepo.getDayById(DAY_ID)).thenReturn(mockDay);
        when(taskRepo.getTasksOfDay(mockDay)).thenReturn(Collections.singletonList(mockTask));
        List<Task> results = taskService.getTasksOfDay(USER_ID, DAY_ID);
        assertEquals(1, results.size());
        assertEquals(TASK_ID, results.get(0).getId());
    }
}