package com.timeplanner.controller;

import com.timeplanner.dto.MacrosDTO;
import com.timeplanner.dto.NotesDTO;
import com.timeplanner.model.Day;
import com.timeplanner.model.DayMark;
import com.timeplanner.service.DayServiceInterface;
import jakarta.persistence.NoResultException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/users/{userId}/days")
@CrossOrigin(origins = "http://localhost:5173")
public class DayController
{
    private final DayServiceInterface dayService;

    @Autowired
    public DayController(DayServiceInterface dayService)
    {
        this.dayService=dayService;
    }

    @PostMapping
    public ResponseEntity<?> createDay(@PathVariable Long userId, @RequestParam LocalDate date)
    {
        try
        {
            Day day=dayService.addDay(userId, date);
            return new ResponseEntity<>(day, HttpStatus.CREATED);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{dayId}/mark")
    public ResponseEntity<?> editMark(@PathVariable Long userId, @PathVariable Long dayId, @RequestParam("value") String dayMark)
    {
        try
        {
            if (dayMark.equals("GOOD") || dayMark.equals("MEDIUM") || dayMark.equals("BAD"))
            {
                Day day=dayService.editMark(userId, dayId, DayMark.valueOf(dayMark));
                return new ResponseEntity<>(day, HttpStatus.OK);
            }
            else return new ResponseEntity<>("Incorrect DayMark",HttpStatus.BAD_REQUEST);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{dayId}/weight")
    public ResponseEntity<?> editWeight(@PathVariable Long userId, @PathVariable Long dayId, @RequestParam("value") Float weight)
    {
        try
        {
            Day day=dayService.editWeight(userId, dayId, weight);
            return new ResponseEntity<>(day, HttpStatus.OK);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{dayId}/calories")
    public ResponseEntity<?> editCalories(@PathVariable Long userId, @PathVariable Long dayId, @RequestParam("value") int calories)
    {
        try
        {
            Day day=dayService.editCalories(userId, dayId, calories);
            return new ResponseEntity<>(day, HttpStatus.OK);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{dayId}/protein")
    public ResponseEntity<?> editProtein(@PathVariable Long userId, @PathVariable Long dayId, @RequestParam("value") int protein)
    {
        try
        {
            Day day=dayService.editProtein(userId, dayId, protein);
            return new ResponseEntity<>(day, HttpStatus.OK);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{dayId}/carbs")
    public ResponseEntity<?> editCarbs(@PathVariable Long userId, @PathVariable Long dayId, @RequestParam("value") int carbs)
    {
        try
        {
            Day day=dayService.editCarbs(userId, dayId, carbs);
            return new ResponseEntity<>(day, HttpStatus.OK);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{dayId}/fats")
    public ResponseEntity<?> editFats(@PathVariable Long userId, @PathVariable Long dayId, @RequestParam("value") int fats)
    {
        try
        {
            Day day=dayService.editFats(userId, dayId, fats);
            return new ResponseEntity<>(day, HttpStatus.OK);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{dayId}/steps")
    public ResponseEntity<?> editSteps(@PathVariable Long userId, @PathVariable Long dayId, @RequestParam("value") int steps)
    {
        try
        {
            Day day=dayService.editSteps(userId, dayId, steps);
            return new ResponseEntity<>(day, HttpStatus.OK);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{dayId}/notes")
    public ResponseEntity<?> editNotes(@PathVariable Long userId, @PathVariable Long dayId, @Valid @RequestBody NotesDTO dto)
    {
        try
        {
            Day day=dayService.editNotes(userId, dayId, dto.notes());
            return new ResponseEntity<>(day, HttpStatus.OK);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{dayId}/macros")
    public ResponseEntity<?> editMacros(@PathVariable Long userId, @PathVariable Long dayId, @Valid @RequestBody MacrosDTO dto)
    {
        try
        {
            Day day=dayService.editMacros(userId,dayId,dto.calories(),dto.protein(),dto.carbs(),dto.fats());
            return new ResponseEntity<>(day, HttpStatus.OK);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/{dayId}")
    public ResponseEntity<?> deleteDay(@PathVariable Long userId, @PathVariable Long dayId)
    {
        try
        {
            dayService.deleteDay(userId,dayId);
            return new ResponseEntity<>(HttpStatus.OK);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping
    public ResponseEntity<?> getDaysOfUser(@PathVariable Long userId)
    {
        try
        {
            List<Day> days=dayService.getDaysOfUser(userId);
            return new ResponseEntity<>(days,HttpStatus.OK);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping(params="date")
    public ResponseEntity<?> getDay(@PathVariable Long userId, @RequestParam LocalDate date)
    {
        try
        {
            Day day=dayService.getDay(userId, date);
            return new ResponseEntity<>(day,HttpStatus.OK);
        }
        catch (NoResultException e)
        {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.NOT_FOUND);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.BAD_REQUEST);
        }
    }
}
