package com.timeplanner.controller;

import com.timeplanner.dto.LoginDTO;
import com.timeplanner.dto.RegisterDTO;
import com.timeplanner.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins="http://localhost:5173", allowCredentials = "true")
public class AuthController
{
    private final AuthService authService;

    @Autowired
    public AuthController(AuthService authService)
    {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterDTO dto)
    {
        try
        {
            authService.registerUser(dto.username(),dto.email(),dto.password());
            return new ResponseEntity<>("Verification email sent", HttpStatus.OK);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/verify-register")
    public ResponseEntity<?> verifyRegister(@RequestParam String email, @RequestParam String otpCode)
    {
        try
        {
            authService.verifyRegisterOtp(email, otpCode);
            return new ResponseEntity<>("Account verified successfully",HttpStatus.OK);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> initiateLogin(@Valid @RequestBody LoginDTO dto)
    {
        try
        {
            authService.initiateLogin(dto.email(), dto.password());
            return new ResponseEntity<>("OTP sent to your email", HttpStatus.OK);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/verify-login")
    public ResponseEntity<?> verifyLogin(@RequestParam String email, @RequestParam String otpCode, @RequestParam boolean rememberMe)
    {
        try
        {
            Map<String, String> tokens=authService.finalizeLogin(email,otpCode,rememberMe);
            String accessToken=tokens.get("accessToken");
            String refreshToken=tokens.get("refreshToken");

            if (refreshToken!=null)
            {
                ResponseCookie cookie= ResponseCookie.from("refreshToken", refreshToken)
                        .httpOnly(true)
                        .secure(false) ///
                        .path("/")
                        .maxAge(30*24*60*60)
                        .build();
                return ResponseEntity.ok()
                        .header(HttpHeaders.SET_COOKIE, cookie.toString())
                        .body(Map.of("accessToken", accessToken));
            }
            else
            {
                return ResponseEntity.ok(Map.of("accessToken", accessToken));
            }
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.BAD_REQUEST);
        }
    }
}
