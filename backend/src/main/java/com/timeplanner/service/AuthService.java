package com.timeplanner.service;

import com.timeplanner.model.RefreshToken;
import com.timeplanner.model.User;
import com.timeplanner.repository.UserRepositoryInterface;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Service
public class AuthService
{
    @Autowired
    private UserRepositoryInterface userRepository;
    @Autowired
    private EmailService emailService;
    @Autowired
    private JwtService jwtService;
    @Autowired
    private RefreshTokenService refreshTokenService;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Transactional
    public void registerUser(String username, String email, String password)
    {
        if (!userRepository.isEmailAvailable(email, -1L) || !userRepository.isUsernameAvailable(username, -1L)) {
            throw new RuntimeException("Username or Email already exists!");
        }
        String hashed=passwordEncoder.encode(password);
        User user=new User(username,email,hashed);
        String otpCode=generateOTP();
        user.setOtpCode(otpCode);
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(5));
        userRepository.addUser(user);
        emailService.sendOtpEmail(email,otpCode);
    }

    @Transactional
    public void verifyRegisterOtp(String email, String otpCode)
    {
        User user=userRepository.getUserByEmail(email);
        if (user==null) throw new RuntimeException("User not found");
        if (user.getIsVerified()) throw new RuntimeException("Account is already verified");
        if (user.getOtpCode()==null || !user.getOtpCode().equals(otpCode)) throw new RuntimeException("Invalid OTP Code");
        if (user.getOtpExpiry().isBefore(LocalDateTime.now())) throw new RuntimeException("OTP Code has expired. Please request a new one");
        user.setIsVerified(true);
        user.setOtpCode(null);
        user.setOtpExpiry(null);
        userRepository.editUser(user);
    }

    @Transactional
    public void initiateLogin(String email, String password)
    {
        User user=userRepository.getUserByEmail(email);
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid email or password.");
        }
        if (!user.getIsVerified()) {
            throw new RuntimeException("Account not verified. Please verify your email first.");
        }
        String otpCode = generateOTP();
        user.setOtpCode(otpCode);
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(5));
        userRepository.editUser(user);
        emailService.sendOtpEmail(user.getEmail(), otpCode);
    }

    @Transactional
    public Map<String, String> finalizeLogin(String email, String otpCode, boolean rememberMe)
    {
        User user=userRepository.getUserByEmail(email);
        if (user==null || user.getOtpCode()==null || !user.getOtpCode().equals(otpCode))
        {
            throw new RuntimeException("Invalid OTP Code");
        }
        if (user.getOtpExpiry().isBefore(LocalDateTime.now()))
        {
            throw new RuntimeException("OTP Code has expired. Please log in again");
        }
        user.setOtpCode(null);
        user.setOtpExpiry(null);
        userRepository.editUser(user);
        Map<String, String> tokens = new HashMap<>();
        String accessToken = jwtService.generateToken(user);
        tokens.put("accessToken", accessToken);
        if (rememberMe) {
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId());
            tokens.put("refreshToken", refreshToken.getToken());
        }
        return tokens;
    }

    private String generateOTP() {
        Random random = new Random();
        int otp = 100000 + random.nextInt(900000);
        return String.valueOf(otp);
    }
}
