package com.timeplanner.service;

import com.timeplanner.model.RefreshToken;
import com.timeplanner.model.User;
import com.timeplanner.repository.RefreshTokenRepositoryInterface;
import com.timeplanner.repository.UserRepositoryInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RefreshTokenServiceTest
{
    @Mock
    private RefreshTokenRepositoryInterface refreshTokenRepository;
    @Mock
    private UserRepositoryInterface userRepository;
    @InjectMocks
    private RefreshTokenService refreshTokenService;

    private User mockUser;
    private RefreshToken mockToken;
    private final Long USER_ID = 1L;
    private final String TOKEN_UUID = "test-uuid-1234-5678";

    @BeforeEach
    void setUp()
    {
        mockUser = new User();
        mockUser.setId(USER_ID);
        mockToken = new RefreshToken();
        mockToken.setId(100L);
        mockToken.setUser(mockUser);
        mockToken.setToken(TOKEN_UUID);
        mockToken.setExpiryDate(LocalDateTime.now().plusDays(30));
    }

    @Test
    void createRefreshToken_Success_ReturnsNewToken()
    {
        when(userRepository.getUserById(USER_ID)).thenReturn(mockUser);
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(invocation -> invocation.getArgument(0));
        RefreshToken result = refreshTokenService.createRefreshToken(USER_ID);
        assertNotNull(result);
        assertEquals(mockUser, result.getUser());
        assertNotNull(result.getToken());
        assertTrue(result.getExpiryDate().isAfter(LocalDateTime.now()));
        verify(refreshTokenRepository, times(1)).save(any(RefreshToken.class));
    }

    @Test
    void createRefreshToken_UserNotFound_ThrowsException()
    {
        when(userRepository.getUserById(USER_ID)).thenReturn(null);
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> refreshTokenService.createRefreshToken(USER_ID));
        assertEquals("User not found", exception.getMessage());
        verify(refreshTokenRepository, never()).save(any());
    }

    @Test
    void findByToken_Success_ReturnsOptional()
    {
        when(refreshTokenRepository.findByToken(TOKEN_UUID)).thenReturn(Optional.of(mockToken));
        Optional<RefreshToken> result = refreshTokenService.findByToken(TOKEN_UUID);
        assertTrue(result.isPresent());
        assertEquals(TOKEN_UUID, result.get().getToken());
    }

    @Test
    void findByToken_NotFound_ReturnsEmptyOptional()
    {
        when(refreshTokenRepository.findByToken(TOKEN_UUID)).thenReturn(Optional.empty());
        Optional<RefreshToken> result = refreshTokenService.findByToken(TOKEN_UUID);
        assertTrue(result.isEmpty());
    }

    @Test
    void verifyExpiration_NotExpired_ReturnsToken()
    {
        RefreshToken result = refreshTokenService.verifyExpiration(mockToken);
        assertNotNull(result);
        assertEquals(TOKEN_UUID, result.getToken());
        verify(refreshTokenRepository, never()).delete(any());
    }

    @Test
    void verifyExpiration_Expired_DeletesTokenAndThrowsException()
    {
        mockToken.setExpiryDate(LocalDateTime.now().minusDays(1));
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> refreshTokenService.verifyExpiration(mockToken));
        assertEquals("Refresh token was expired. Please make a new signin request.", exception.getMessage());
        verify(refreshTokenRepository, times(1)).delete(mockToken);
    }

    @Test
    void deleteByUserId_UserExists_DeletesTokens()
    {
        when(userRepository.getUserById(USER_ID)).thenReturn(mockUser);
        refreshTokenService.deleteByUserId(USER_ID);
        verify(refreshTokenRepository, times(1)).deleteByUser(mockUser);
    }

    @Test
    void deleteByUserId_UserNotFound_DoesNothing()
    {
        when(userRepository.getUserById(USER_ID)).thenReturn(null);
        refreshTokenService.deleteByUserId(USER_ID);
        verify(refreshTokenRepository, never()).deleteByUser(any());
    }

    @Test
    void deleteToken_Success_DeletesToken()
    {
        refreshTokenService.deleteToken(mockToken);
        verify(refreshTokenRepository, times(1)).delete(mockToken);
    }
}