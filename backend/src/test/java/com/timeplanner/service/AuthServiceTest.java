package com.timeplanner.service;

import com.timeplanner.model.RefreshToken;
import com.timeplanner.model.User;
import com.timeplanner.repository.UserRepositoryInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest
{
    @Mock
    private UserRepositoryInterface userRepository;
    @Mock
    private EmailService emailService;
    @Mock
    private JwtService jwtService;
    @Mock
    private RefreshTokenService refreshTokenService;
    @Mock
    private PasswordEncoder injectedPasswordEncoder;

    @InjectMocks
    private AuthService authService;
    @Captor
    private ArgumentCaptor<User> userCaptor;

    private User mockUser;
    private RefreshToken mockRefreshToken;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    private final String USERNAME = "testuser";
    private final String EMAIL = "test@gmail.com";
    private final String RAW_PASSWORD = "password123";
    private final String VALID_OTP = "123456";

    @BeforeEach
    void setUp()
    {
        mockUser = new User();
        mockUser.setId(1L);
        mockUser.setUsername(USERNAME);
        mockUser.setEmail(EMAIL);
        mockUser.setPassword(passwordEncoder.encode(RAW_PASSWORD));
        mockUser.setIsVerified(true);
        mockUser.setOtpCode(VALID_OTP);
        mockUser.setOtpExpiry(LocalDateTime.now().plusMinutes(5));
        mockRefreshToken = new RefreshToken();
        mockRefreshToken.setToken("refresh-uuid-123");
        mockRefreshToken.setUser(mockUser);
    }

    @Test
    void registerUser_Success_CreatesUserAndSendsEmail()
    {
        when(userRepository.isEmailAvailable(EMAIL, -1L)).thenReturn(true);
        when(userRepository.isUsernameAvailable(USERNAME, -1L)).thenReturn(true);
        when(injectedPasswordEncoder.encode(RAW_PASSWORD)).thenReturn(passwordEncoder.encode(RAW_PASSWORD));
        authService.registerUser(USERNAME, EMAIL, RAW_PASSWORD);
        verify(userRepository).addUser(userCaptor.capture());
        User savedUser = userCaptor.getValue();
        assertEquals(USERNAME, savedUser.getUsername());
        assertNotNull(savedUser.getOtpCode());
        assertTrue(passwordEncoder.matches(RAW_PASSWORD, savedUser.getPassword()));
        verify(emailService, times(1)).sendOtpEmail(eq(EMAIL), anyString());
    }

    @Test
    void registerUser_EmailAlreadyExists_ThrowsException()
    {
        when(userRepository.isEmailAvailable(EMAIL, -1L)).thenReturn(false);
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> authService.registerUser(USERNAME, EMAIL, RAW_PASSWORD));
        assertEquals("Username or Email already exists!", exception.getMessage());
        verify(userRepository, never()).addUser(any());
    }

    @Test
    void verifyRegisterOtp_Success_VerifiesUser()
    {
        mockUser.setIsVerified(false);
        when(userRepository.getUserByEmail(EMAIL)).thenReturn(Optional.ofNullable(mockUser));
        authService.verifyRegisterOtp(EMAIL, VALID_OTP);
        assertTrue(mockUser.getIsVerified());
        assertNull(mockUser.getOtpCode());
        verify(userRepository, times(1)).editUser(mockUser);
    }

    @Test
    void verifyRegisterOtp_ExpiredOtp_ThrowsException()
    {
        mockUser.setIsVerified(false);
        mockUser.setOtpExpiry(LocalDateTime.now().minusMinutes(1));
        when(userRepository.getUserByEmail(EMAIL)).thenReturn(Optional.ofNullable(mockUser));
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> authService.verifyRegisterOtp(EMAIL, VALID_OTP));
        assertEquals("OTP Code has expired. Please request a new one", exception.getMessage());
        verify(userRepository, never()).editUser(any());
    }

    @Test
    void initiateLogin_Success_UpdatesOtpAndSendsEmail()
    {
        when(userRepository.getUserByEmail(EMAIL)).thenReturn(Optional.ofNullable(mockUser));
        when(injectedPasswordEncoder.matches(RAW_PASSWORD, mockUser.getPassword())).thenReturn(true);
        authService.initiateLogin(EMAIL, RAW_PASSWORD);
        verify(userRepository, times(1)).editUser(mockUser);
        verify(emailService, times(1)).sendOtpEmail(eq(EMAIL), anyString());
    }

    @Test
    void initiateLogin_WrongPassword_ThrowsException()
    {
        when(userRepository.getUserByEmail(EMAIL)).thenReturn(Optional.ofNullable(mockUser));
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> authService.initiateLogin(EMAIL, "wrongPassword"));
        assertEquals("Invalid email or password.", exception.getMessage());
    }

    @Test
    void initiateLogin_UnverifiedAccount_ThrowsUnverifiedException()
    {
        mockUser.setIsVerified(false);
        when(userRepository.getUserByEmail(EMAIL)).thenReturn(Optional.ofNullable(mockUser));
        when(injectedPasswordEncoder.matches(RAW_PASSWORD, mockUser.getPassword())).thenReturn(true);
        assertThrows(UnverifiedAccountException.class,
                () -> authService.initiateLogin(EMAIL, RAW_PASSWORD));
    }

    @Test
    void finalizeLogin_SuccessWithRememberMe_ReturnsBothTokens()
    {
        when(userRepository.getUserByEmail(EMAIL)).thenReturn(Optional.ofNullable(mockUser));
        when(jwtService.generateToken(mockUser)).thenReturn("jwt-access-token");
        when(refreshTokenService.createRefreshToken(mockUser.getId())).thenReturn(mockRefreshToken);
        Map<String, Object> result = authService.finalizeLogin(EMAIL, VALID_OTP, true);
        assertEquals("jwt-access-token", result.get("accessToken"));
        assertEquals("refresh-uuid-123", result.get("refreshToken"));
        assertEquals(1L, result.get("userId"));
        assertEquals(USERNAME, result.get("username"));
        assertNull(mockUser.getOtpCode());
        verify(userRepository, times(1)).editUser(mockUser);
    }

    @Test
    void finalizeLogin_InvalidOtp_ThrowsException()
    {
        when(userRepository.getUserByEmail(EMAIL)).thenReturn(Optional.ofNullable(mockUser));
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> authService.finalizeLogin(EMAIL, "000000", false));
        assertEquals("Invalid OTP Code", exception.getMessage());
    }

    @Test
    void refreshAccessToken_Success_ReturnsNewAccessToken()
    {
        when(refreshTokenService.findByToken("refresh-uuid-123")).thenReturn(Optional.of(mockRefreshToken));
        when(refreshTokenService.verifyExpiration(mockRefreshToken)).thenReturn(mockRefreshToken);
        when(jwtService.generateToken(mockUser)).thenReturn("new-jwt-access-token");
        Map<String, Object> result = authService.refreshAccessToken("refresh-uuid-123");
        assertEquals("new-jwt-access-token", result.get("accessToken"));
        assertEquals(1L, result.get("userId"));
    }

    @Test
    void refreshAccessToken_TokenNotFound_ThrowsException()
    {
        when(refreshTokenService.findByToken("invalid-token")).thenReturn(Optional.empty());
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> authService.refreshAccessToken("invalid-token"));
        assertEquals("Refresh Token not found", exception.getMessage());
    }

    @Test
    void logoutUser_TokenExists_DeletesToken()
    {
        when(refreshTokenService.findByToken("refresh-uuid-123")).thenReturn(Optional.of(mockRefreshToken));
        authService.logoutUser("refresh-uuid-123");
        verify(refreshTokenService, times(1)).deleteToken(mockRefreshToken);
    }
}
