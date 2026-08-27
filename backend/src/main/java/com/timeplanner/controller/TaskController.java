package com.timeplanner.controller;

import com.timeplanner.dto.NewTaskDTO;
import com.timeplanner.model.Task;
import com.timeplanner.service.TaskServiceInterface;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/users/{userId}/days/{dayId}/tasks")
@CrossOrigin(origins = "http://localhost:5173")
public class TaskController
{
    private final TaskServiceInterface taskService;

    @Autowired
    public TaskController(TaskServiceInterface taskService)
    {
        this.taskService=taskService;
    }

    @PostMapping
    public ResponseEntity<?> addTask(@PathVariable Long userId, @PathVariable Long dayId, @Valid @RequestBody NewTaskDTO dto)
    {
        try
        {
            Task task=taskService.addTask(userId,dayId,dto.start(),dto.end(),dto.description());
            return new ResponseEntity<>(task, HttpStatus.CREATED);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{taskId}/start")
    public ResponseEntity<?> editStartTime(@PathVariable Long userId, @PathVariable Long dayId, @PathVariable Long taskId, @RequestParam("value") LocalTime start)
    {
        try
        {
            Task task=taskService.editStartTime(userId,dayId,taskId,start);
            return new ResponseEntity<>(task,HttpStatus.OK);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{taskId}/end")
    public ResponseEntity<?> editEndTime(@PathVariable Long userId, @PathVariable Long dayId, @PathVariable Long taskId, @RequestParam("value") LocalTime end)
    {
        try
        {
            Task task=taskService.editEndTime(userId,dayId,taskId,end);
            return new ResponseEntity<>(task,HttpStatus.OK);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{taskId}/description")
    public ResponseEntity<?> editDescription(@PathVariable Long userId, @PathVariable Long dayId, @PathVariable Long taskId, @RequestParam("value") String description)
    {
        try
        {
            Task task=taskService.editDescription(userId,dayId,taskId,description);
            return new ResponseEntity<>(task,HttpStatus.OK);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<?> deleteTask(@PathVariable Long userId, @PathVariable Long dayId, @PathVariable Long taskId)
    {
        try
        {
            taskService.deleteTask(userId,dayId,taskId);
            return new ResponseEntity<>(HttpStatus.OK);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping
    public ResponseEntity<?> getTasks(@PathVariable Long userId, @PathVariable Long dayId)
    {
        try
        {
            List<Task> tasks=taskService.getTasksOfDay(userId,dayId);
            return new ResponseEntity<>(tasks,HttpStatus.OK);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.BAD_REQUEST);
        }
    }
}
