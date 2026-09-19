package com.timeplanner.service;

import com.timeplanner.model.User;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;
    private User mockUser;
    private final String TEST_SECRET = "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970";
    private final int TEST_EXPIRATION = 1000 * 60 * 60;

    @BeforeEach
    void setUp()
    {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secretKey", TEST_SECRET);
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", TEST_EXPIRATION);
        mockUser = new User();
        mockUser.setEmail("test@gmail.com");
    }

    @Test
    void generateToken_Success_ReturnsValidJwtString()
    {
        String token = jwtService.generateToken(mockUser);
        assertNotNull(token);
        assertFalse(token.isEmpty());
        assertEquals(3, token.split("\\.").length);
    }

    @Test
    void extractEmail_Success_ReturnsCorrectEmail()
    {
        String token = jwtService.generateToken(mockUser);
        String extractedEmail = jwtService.extractEmail(token);
        assertEquals("test@gmail.com", extractedEmail);
    }

    @Test
    void isTokenValid_CorrectTokenAndEmail_ReturnsTrue()
    {
        String token = jwtService.generateToken(mockUser);
        boolean isValid = jwtService.isTokenValid(token, "test@gmail.com");
        assertTrue(isValid);
    }

    @Test
    void isTokenValid_WrongEmail_ReturnsFalse()
    {
        String token = jwtService.generateToken(mockUser);
        boolean isValid = jwtService.isTokenValid(token, "hacker@gmail.com");
        assertFalse(isValid);
    }

    @Test
    void extractEmail_ExpiredToken_ThrowsExpiredJwtException()
    {
        String expiredToken = Jwts.builder()
                .subject(mockUser.getEmail())
                .issuedAt(new Date(System.currentTimeMillis() - 10000))
                .expiration(new Date(System.currentTimeMillis() - 5000))
                .signWith(Keys.hmacShaKeyFor(TEST_SECRET.getBytes()))
                .compact();
        assertThrows(ExpiredJwtException.class, () -> jwtService.extractEmail(expiredToken));
    }
}