package com.timeplanner.controller;

import com.timeplanner.dto.VerifyDTO;
import com.timeplanner.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthControllerTest {
    private final AuthService authService = mock(AuthService.class);

    @Test
    void verifyLoginWithoutRememberMeDoesNotSetRefreshCookie() {
        AuthController controller = new AuthController(authService, false, "Lax");
        when(authService.finalizeLogin("user@example.com", "123456", false))
                .thenReturn(Map.of("accessToken", "access", "userId", 1L, "username", "user"));

        ResponseEntity<?> response = controller.verifyLogin(new VerifyDTO("user@example.com", "123456", false));

        assertEquals(200, response.getStatusCode().value());
        assertFalse(response.getHeaders().containsKey(HttpHeaders.SET_COOKIE));
    }

    @Test
    void refreshCookieUsesConfiguredAttributesForLoginAndLogout() {
        AuthController controller = new AuthController(authService, true, "None");
        when(authService.finalizeLogin("user@example.com", "123456", true))
                .thenReturn(Map.of("accessToken", "access", "refreshToken", "refresh", "userId", 1L, "username", "user"));

        ResponseEntity<?> login = controller.verifyLogin(new VerifyDTO("user@example.com", "123456", true));
        String loginCookie = login.getHeaders().getFirst(HttpHeaders.SET_COOKIE);
        assertNotNull(loginCookie);
        assertTrue(loginCookie.contains("Secure"));
        assertTrue(loginCookie.contains("SameSite=None"));

        ResponseEntity<?> logout = controller.logout("refresh");
        String logoutCookie = logout.getHeaders().getFirst(HttpHeaders.SET_COOKIE);
        assertNotNull(logoutCookie);
        assertTrue(logoutCookie.contains("Secure"));
        assertTrue(logoutCookie.contains("SameSite=None"));
        assertTrue(logoutCookie.contains("Max-Age=0"));
    }
}
