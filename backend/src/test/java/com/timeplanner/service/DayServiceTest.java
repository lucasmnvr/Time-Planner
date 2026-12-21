package com.timeplanner.service;

import com.timeplanner.model.Day;
import com.timeplanner.model.User;
import com.timeplanner.repository.DayRepositoryInterface;
import com.timeplanner.repository.UserRepositoryInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DayServiceTest
{
    @Mock
    private UserRepositoryInterface userRepo;
    @Mock
    private DayRepositoryInterface dayRepo;
    @InjectMocks
    private DayService dayService;

    private User mockUser;
    private Day mockDay;
    private final Long USER_ID=1L;
    private final Long DAY_ID=100L;
    private final LocalDate TEST_DATE = LocalDate.of(2026, 9, 15);

    @BeforeEach
    void setUp()
    {
        mockUser=new User();
        mockUser.setId(USER_ID);
        mockUser.setEmail("test@gmail.com");
        mockDay=new Day();
        mockDay.setId(DAY_ID);
        mockDay.setUser(mockUser);
        mockDay.setDate(TEST_DATE);
    }

    @Test
    void addDay_Success_ReturnsNewDay()
    {
        when(userRepo.getUserById(USER_ID)).thenReturn(mockUser);
        Day savedDay = new Day(mockUser, TEST_DATE);
        savedDay.setId(200L);
        when(dayRepo.addDay(any(Day.class))).thenReturn(savedDay);
        Day result = dayService.addDay(USER_ID, TEST_DATE);
        assertNotNull(result);
        assertEquals(200L, result.getId());
        verify(dayRepo, times(1)).addDay(any(Day.class));
    }

    @Test
    void addDay_UserNotFound_ThrowsException()
    {
        when(userRepo.getUserById(USER_ID)).thenReturn(null);
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> dayService.addDay(USER_ID, TEST_DATE));
        assertEquals("User not found!", exception.getMessage());
        verify(dayRepo, never()).addDay(any());
    }

    @Test
    void addDay_DayAlreadyExists_ThrowsIllegalArgumentException()
    {
        when(userRepo.getUserById(USER_ID)).thenReturn(mockUser);
        Day dayWithoutId = new Day(mockUser, TEST_DATE);
        dayWithoutId.setId(null);
        when(dayRepo.addDay(any(Day.class))).thenReturn(dayWithoutId);
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> dayService.addDay(USER_ID, TEST_DATE));
        assertEquals("This day already exists for user", exception.getMessage());
    }

    @Test
    void getDayById_Success_ReturnsDay()
    {
        when(dayRepo.getDayById(DAY_ID)).thenReturn(mockDay);
        Day result = dayService.getDayById(USER_ID, DAY_ID);
        assertNotNull(result);
        assertEquals(DAY_ID, result.getId());
    }

    @Test
    void getDayById_DayNotFound_ThrowsException()
    {
        when(dayRepo.getDayById(DAY_ID)).thenReturn(null);
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> dayService.getDayById(USER_ID, DAY_ID));
        assertEquals("Day not found", exception.getMessage());
    }

    @Test
    void getDayById_AccessDenied_ThrowsException()
    {
        User hacker = new User();
        hacker.setId(99L);
        mockDay.setUser(hacker);
        when(dayRepo.getDayById(DAY_ID)).thenReturn(mockDay);
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> dayService.getDayById(USER_ID, DAY_ID));
        assertEquals("Access denied!", exception.getMessage());
    }

    @Test
    void deleteDay_Success_DeletesDay()
    {
        when(dayRepo.getDayById(DAY_ID)).thenReturn(mockDay);
        dayService.deleteDay(USER_ID, DAY_ID);
        verify(dayRepo, times(1)).deleteDay(mockDay);
    }

    @Test
    void deleteDay_AccessDenied_ThrowsException()
    {
        User altUser = new User();
        altUser.setId(2L);
        mockDay.setUser(altUser);
        when(dayRepo.getDayById(DAY_ID)).thenReturn(mockDay);
        assertThrows(RuntimeException.class, () -> dayService.deleteDay(USER_ID, DAY_ID));
        verify(dayRepo, never()).deleteDay(any());
    }

    @Test
    void editWeight_Success_UpdatesAndReturnsDay()
    {
        Float newWeight = 81.5f;
        when(dayRepo.getDayById(DAY_ID)).thenReturn(mockDay);
        when(dayRepo.editDay(any(Day.class))).thenReturn(mockDay);
        Day result = dayService.editWeight(USER_ID, DAY_ID, newWeight);
        assertEquals(newWeight, result.getWeight());
        verify(dayRepo, times(1)).editDay(mockDay);
    }

    @Test
    void editMacros_Success_UpdatesAndReturnsDay()
    {
        when(dayRepo.getDayById(DAY_ID)).thenReturn(mockDay);
        when(dayRepo.editDay(any(Day.class))).thenReturn(mockDay);
        Day result = dayService.editMacros(USER_ID, DAY_ID, 2500, 180, 200, 70);
        assertEquals(2500, result.getCalories());
        assertEquals(180, result.getProtein());
        assertEquals(200, result.getCarbs());
        assertEquals(70, result.getFats());
        verify(dayRepo, times(1)).editDay(mockDay);
    }

    @Test
    void getDaysOfUser_Success_ReturnsList()
    {
        when(userRepo.getUserById(USER_ID)).thenReturn(mockUser);
        when(dayRepo.getDaysOfUser(mockUser)).thenReturn(Collections.singletonList(mockDay));
        List<Day> results = dayService.getDaysOfUser(USER_ID);
        assertEquals(1, results.size());
        assertEquals(DAY_ID, results.get(0).getId());
    }

    @Test
    void getDay_Success_ReturnsDay()
    {
        when(userRepo.getUserById(USER_ID)).thenReturn(mockUser);
        when(dayRepo.getDayByDate(TEST_DATE, mockUser)).thenReturn(Optional.of(mockDay));
        Day result = dayService.getDay(USER_ID, TEST_DATE);
        assertNotNull(result);
        assertEquals(TEST_DATE, result.getDate());
    }

    @Test
    void getDay_WhenUserExists_ReturnsDay()
    {
        Long userId=1L;
        LocalDate date= LocalDate.of(2026,9,15);

        User mockUser=new User();
        mockUser.setId(userId);
        mockUser.setEmail("test@gmail.com");

        Day mockDay=new Day();
        mockDay.setDate(date);
        mockDay.setUser(mockUser);

        when(userRepo.getUserById(userId)).thenReturn(mockUser);
        when(dayRepo.getDayByDate(date, mockUser)).thenReturn(Optional.of(mockDay));
        Day result=dayService.getDay(userId, date);

        assertNotNull(result, "Returned day should not be null");
        assertEquals(date, result.getDate(), "Date should be the same");
        assertEquals(userId, result.getUser().getId(), "User Id should be the same");
        verify(userRepo, times(1)).getUserById(userId);
    }

    @Test
    void getDay_UserNotFound_ThrowsRuntimeException()
    {
        Long userId=99L;
        LocalDate date= LocalDate.of(2026,9,15);

        when(userRepo.getUserById(userId)).thenReturn(null);
        RuntimeException exception=assertThrows(RuntimeException.class, () -> {
            dayService.getDay(userId, date);
        });
        assertEquals("User not found!", exception.getMessage());
        verify(userRepo, times(1)).getUserById(userId);
    }
}
