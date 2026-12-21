package com.timeplanner.controller;

import com.timeplanner.dto.EmailDTO;
import com.timeplanner.dto.LoginDTO;
import com.timeplanner.dto.RegisterDTO;
import com.timeplanner.dto.VerifyDTO;
import com.timeplanner.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController
{
    private final AuthService authService;
    private final boolean cookieSecure;
    private final String cookieSameSite;

    @Autowired
    public AuthController(AuthService authService,
                          @Value("${app.auth.cookie-secure}") boolean cookieSecure,
                          @Value("${app.auth.cookie-same-site}") String cookieSameSite)
    {
        this.authService = authService;
        this.cookieSecure = cookieSecure;
        this.cookieSameSite = cookieSameSite;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterDTO dto)
    {
        authService.registerUser(dto.username(),dto.email(),dto.password());
        return new ResponseEntity<>("Verification email sent", HttpStatus.OK);
    }

    @PostMapping("/verify-register")
    public ResponseEntity<?> verifyRegister(@Valid @RequestBody VerifyDTO dto)
    {
        authService.verifyRegisterOtp(dto.email(), dto.otpCode());
        return new ResponseEntity<>("Account verified successfully",HttpStatus.OK);
    }

    @PostMapping("/login")
    public ResponseEntity<?> initiateLogin(@Valid @RequestBody LoginDTO dto)
    {
        authService.initiateLogin(dto.email(), dto.password());
        return new ResponseEntity<>("OTP sent to your email", HttpStatus.OK);
    }

    @PostMapping("/verify-login")
    public ResponseEntity<?> verifyLogin(@Valid @RequestBody VerifyDTO dto)
    {
        Map<String, Object> tokens=authService.finalizeLogin(dto.email(), dto.otpCode(), dto.rememberMe());
        String accessToken=tokens.get("accessToken").toString();
        Object refreshTokenValue=tokens.get("refreshToken");
        Long userId = Long.parseLong(tokens.get("userId").toString());
        String username = tokens.get("username").toString();

        if (refreshTokenValue!=null)
        {
            ResponseCookie cookie= ResponseCookie.from("refreshToken", refreshTokenValue.toString())
                    .httpOnly(true)
                    .secure(cookieSecure)
                    .sameSite(cookieSameSite)
                    .path("/")
                    .maxAge(30*24*60*60)
                    .build();
            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE, cookie.toString())
                    .body(Map.of("accessToken", accessToken, "userId", userId, "username", username));
        }
        else
        {
            return ResponseEntity.ok(Map.of("accessToken", accessToken, "userId", userId, "username", username));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@CookieValue(name = "refreshToken", required = false) String refreshToken) {
        if (refreshToken != null) {
            try
            {
                authService.logoutUser(refreshToken);
            }
            catch (Exception ignored)
            {

            }
        }
        ResponseCookie cookie = ResponseCookie.from("refreshToken", "")
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite(cookieSameSite)
                .path("/")
                .maxAge(0)
                .build();
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(Map.of("message", "Logged out successfully"));
    }

    @PostMapping("/resend")
    public ResponseEntity<?> resendCode(@Valid @RequestBody EmailDTO dto)
    {
        authService.resendCode(dto.email());
        return new ResponseEntity<>("OTP sent to your email", HttpStatus.OK);
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@CookieValue(name = "refreshToken", required = false) String refreshToken)
    {
        if (refreshToken == null) return ResponseEntity.status(401).build();
        Map<String, Object> responseBody = authService.refreshAccessToken(refreshToken);
        return ResponseEntity.ok(responseBody);
    }
}
