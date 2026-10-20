package com.timeplanner.controller;

import com.timeplanner.dto.MacrosDTO;
import com.timeplanner.dto.NotesDTO;
import com.timeplanner.model.Day;
import com.timeplanner.model.DayMark;
import com.timeplanner.service.DayServiceInterface;
import jakarta.persistence.NoResultException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/users/{userId}/days")
public class DayController
{
    private final DayServiceInterface dayService;

    @Autowired
    public DayController(DayServiceInterface dayService)
    {
        this.dayService=dayService;
    }

    @PostMapping
    public ResponseEntity<?> createDay(@PathVariable Long userId, @RequestParam LocalDate date, Authentication authentication)
    {
        Long loggedInUserId = Long.parseLong(authentication.getName());
        if (!loggedInUserId.equals(userId))
        {
            return new ResponseEntity<>("Access denied!", HttpStatus.FORBIDDEN);
        }
        Day day=dayService.addDay(userId, date);
        return new ResponseEntity<>(day, HttpStatus.CREATED);
    }

    @PutMapping("/{dayId}/mark")
    public ResponseEntity<?> editMark(@PathVariable Long userId, @PathVariable Long dayId, @RequestParam("value") String dayMark, Authentication authentication)
    {
        Long loggedInUserId = Long.parseLong(authentication.getName());
        if (!loggedInUserId.equals(userId))
        {
            return new ResponseEntity<>("Access denied!", HttpStatus.FORBIDDEN);
        }
        if (dayMark.equals("GOOD") || dayMark.equals("MEDIUM") || dayMark.equals("BAD"))
        {
            Day day=dayService.editMark(userId, dayId, DayMark.valueOf(dayMark));
            return new ResponseEntity<>(day, HttpStatus.OK);
        }
        else return new ResponseEntity<>("Incorrect DayMark", HttpStatus.BAD_REQUEST);
    }

    @PutMapping("/{dayId}/weight")
    public ResponseEntity<?> editWeight(@PathVariable Long userId, @PathVariable Long dayId, @RequestParam("value") Float weight, Authentication authentication)
    {
        Long loggedInUserId = Long.parseLong(authentication.getName());
        if (!loggedInUserId.equals(userId))
        {
            return new ResponseEntity<>("Access denied!", HttpStatus.FORBIDDEN);
        }
        if (weight<0) return new ResponseEntity<>("Negative values not allowed!", HttpStatus.BAD_REQUEST);
        Day day=dayService.editWeight(userId, dayId, weight);
        return new ResponseEntity<>(day, HttpStatus.OK);
    }

    @PutMapping("/{dayId}/calories")
    public ResponseEntity<?> editCalories(@PathVariable Long userId, @PathVariable Long dayId, @RequestParam("value") int calories, Authentication authentication)
    {
        Long loggedInUserId = Long.parseLong(authentication.getName());
        if (!loggedInUserId.equals(userId))
        {
            return new ResponseEntity<>("Access denied!", HttpStatus.FORBIDDEN);
        }
        if (calories<0) return new ResponseEntity<>("Negative values not allowed!", HttpStatus.BAD_REQUEST);
        Day day=dayService.editCalories(userId, dayId, calories);
        return new ResponseEntity<>(day, HttpStatus.OK);
    }

    @PutMapping("/{dayId}/protein")
    public ResponseEntity<?> editProtein(@PathVariable Long userId, @PathVariable Long dayId, @RequestParam("value") int protein, Authentication authentication)
    {
        Long loggedInUserId = Long.parseLong(authentication.getName());
        if (!loggedInUserId.equals(userId))
        {
            return new ResponseEntity<>("Access denied!", HttpStatus.FORBIDDEN);
        }
        if (protein<0) return new ResponseEntity<>("Negative values not allowed!", HttpStatus.BAD_REQUEST);
        Day day=dayService.editProtein(userId, dayId, protein);
        return new ResponseEntity<>(day, HttpStatus.OK);
    }

    @PutMapping("/{dayId}/carbs")
    public ResponseEntity<?> editCarbs(@PathVariable Long userId, @PathVariable Long dayId, @RequestParam("value") int carbs, Authentication authentication)
    {
        Long loggedInUserId = Long.parseLong(authentication.getName());
        if (!loggedInUserId.equals(userId))
        {
            return new ResponseEntity<>("Access denied!", HttpStatus.FORBIDDEN);
        }
        if (carbs<0) return new ResponseEntity<>("Negative values not allowed!", HttpStatus.BAD_REQUEST);
        Day day=dayService.editCarbs(userId, dayId, carbs);
        return new ResponseEntity<>(day, HttpStatus.OK);
    }

    @PutMapping("/{dayId}/fats")
    public ResponseEntity<?> editFats(@PathVariable Long userId, @PathVariable Long dayId, @RequestParam("value") int fats, Authentication authentication)
    {
        Long loggedInUserId = Long.parseLong(authentication.getName());
        if (!loggedInUserId.equals(userId))
        {
            return new ResponseEntity<>("Access denied!", HttpStatus.FORBIDDEN);
        }
        if (fats<0) return new ResponseEntity<>("Negative values not allowed!", HttpStatus.BAD_REQUEST);
        Day day=dayService.editFats(userId, dayId, fats);
        return new ResponseEntity<>(day, HttpStatus.OK);
    }

    @PutMapping("/{dayId}/steps")
    public ResponseEntity<?> editSteps(@PathVariable Long userId, @PathVariable Long dayId, @RequestParam("value") int steps, Authentication authentication)
    {
        Long loggedInUserId = Long.parseLong(authentication.getName());
        if (!loggedInUserId.equals(userId))
        {
            return new ResponseEntity<>("Access denied!", HttpStatus.FORBIDDEN);
        }
        if (steps<0) return new ResponseEntity<>("Negative values not allowed!", HttpStatus.BAD_REQUEST);
        Day day=dayService.editSteps(userId, dayId, steps);
        return new ResponseEntity<>(day, HttpStatus.OK);
    }

    @PutMapping("/{dayId}/notes")
    public ResponseEntity<?> editNotes(@PathVariable Long userId, @PathVariable Long dayId, @Valid @RequestBody NotesDTO dto, Authentication authentication)
    {
        Long loggedInUserId = Long.parseLong(authentication.getName());
        if (!loggedInUserId.equals(userId))
        {
            return new ResponseEntity<>("Access denied!", HttpStatus.FORBIDDEN);
        }
        Day day=dayService.editNotes(userId, dayId, dto.notes());
        return new ResponseEntity<>(day, HttpStatus.OK);
    }

    @PutMapping("/{dayId}/macros")
    public ResponseEntity<?> editMacros(@PathVariable Long userId, @PathVariable Long dayId, @Valid @RequestBody MacrosDTO dto, Authentication authentication)
    {
        Long loggedInUserId = Long.parseLong(authentication.getName());
        if (!loggedInUserId.equals(userId))
        {
            return new ResponseEntity<>("Access denied!", HttpStatus.FORBIDDEN);
        }
        Day day=dayService.editMacros(userId,dayId,dto.calories(),dto.protein(),dto.carbs(),dto.fats());
        return new ResponseEntity<>(day, HttpStatus.OK);
    }

    @DeleteMapping("/{dayId}")
    public ResponseEntity<?> deleteDay(@PathVariable Long userId, @PathVariable Long dayId, Authentication authentication)
    {
        Long loggedInUserId = Long.parseLong(authentication.getName());
        if (!loggedInUserId.equals(userId))
        {
            return new ResponseEntity<>("Access denied!", HttpStatus.FORBIDDEN);
        }
        dayService.deleteDay(userId,dayId);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<?> getDaysOfUser(@PathVariable Long userId, Authentication authentication)
    {
        Long loggedInUserId = Long.parseLong(authentication.getName());
        if (!loggedInUserId.equals(userId))
        {
            return new ResponseEntity<>("Access denied!", HttpStatus.FORBIDDEN);
        }
        List<Day> days=dayService.getDaysOfUser(userId);
        return new ResponseEntity<>(days,HttpStatus.OK);
    }

    @GetMapping(params="date")
    public ResponseEntity<?> getDay(@PathVariable Long userId, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date, Authentication authentication)
    {
        Long loggedInUserId = Long.parseLong(authentication.getName());
        if (!loggedInUserId.equals(userId))
        {
            return new ResponseEntity<>("Access denied!", HttpStatus.FORBIDDEN);
        }
        Day day=dayService.getDay(userId, date);
        return new ResponseEntity<>(day,HttpStatus.OK);
    }
}
