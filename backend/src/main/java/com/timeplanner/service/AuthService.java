package com.timeplanner.service;

import com.timeplanner.model.RefreshToken;
import com.timeplanner.model.User;
import com.timeplanner.repository.UserRepositoryInterface;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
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
    @Autowired
    private PasswordEncoder passwordEncoder;

    private static final SecureRandom secureRandom=new SecureRandom();

    @Transactional
    public void registerUser(String username, String email, String password)
    {
        if (!userRepository.isEmailAvailable(email, -1L) || !userRepository.isUsernameAvailable(username, -1L))
        {
            throw new RuntimeException("Username or Email already exists!");
        }
        String hashed=passwordEncoder.encode(password);
        User user=new User(username,email,hashed);
        user.setRole("USER");
        String otpCode=generateOTP();
        user.setOtpCode(otpCode);
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(5));
        userRepository.addUser(user);
        emailService.sendOtpEmail(email,otpCode);
    }

    @Transactional
    public void verifyRegisterOtp(String email, String otpCode)
    {
        Optional<User> u=userRepository.getUserByEmail(email);
        if (u.isPresent())
        {
            User user=u.get();
            if (user.getIsVerified()) throw new RuntimeException("Account is already verified");
            if (user.getOtpCode()==null || !user.getOtpCode().equals(otpCode)) throw new RuntimeException("Invalid OTP Code");
            if (user.getOtpExpiry().isBefore(LocalDateTime.now())) throw new RuntimeException("OTP Code has expired. Please request a new one");
            user.setIsVerified(true);
            user.setOtpCode(null);
            user.setOtpExpiry(null);
            userRepository.editUser(user);
        }
        else throw new RuntimeException("User not found");
    }

    @Transactional(dontRollbackOn = UnverifiedAccountException.class)
    public void initiateLogin(String email, String password)
    {
        Optional<User> u=userRepository.getUserByEmail(email);
        if (u.isEmpty() || !passwordEncoder.matches(password, u.get().getPassword()))
        {
            throw new RuntimeException("Invalid email or password.");
        }
        else
        {
            User user=u.get();
            String otpCode = generateOTP();
            user.setOtpCode(otpCode);
            user.setOtpExpiry(LocalDateTime.now().plusMinutes(5));
            userRepository.editUser(user);
            emailService.sendOtpEmail(user.getEmail(), otpCode);
            if (!user.getIsVerified())
            {
                throw new UnverifiedAccountException("UNVERIFIED_ACCOUNT");
            }
        }
    }

    @Transactional
    public Map<String, Object> finalizeLogin(String email, String otpCode, boolean rememberMe)
    {
        Optional<User> u=userRepository.getUserByEmail(email);
        if (u.isPresent() && !u.get().getIsVerified())
        {
            throw new RuntimeException("Account not verified. Please verify your account first.");
        }
        if (u.isEmpty() || u.get().getOtpCode()==null || !u.get().getOtpCode().equals(otpCode))
        {
            throw new RuntimeException("Invalid OTP Code");
        }
        if (u.get().getOtpExpiry().isBefore(LocalDateTime.now()))
        {
            throw new RuntimeException("OTP Code has expired. Please log in again");
        }
        User user=u.get();
        user.setOtpCode(null);
        user.setOtpExpiry(null);
        userRepository.editUser(user);
        Map<String, Object> tokens = new HashMap<>();
        String accessToken = jwtService.generateToken(user);
        tokens.put("accessToken", accessToken);
        tokens.put("userId", user.getId());
        tokens.put("username", user.getUsername());
        if (rememberMe)
        {
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId());
            tokens.put("refreshToken", refreshToken.getToken());
        }
        return tokens;
    }

    @Transactional
    public void resendCode(String email)
    {
        Optional<User> u=userRepository.getUserByEmail(email);
        if (u.isEmpty()) throw new RuntimeException("User not found");
        else
        {
            User user=u.get();
            String otpCode = generateOTP();
            user.setOtpCode(otpCode);
            user.setOtpExpiry(LocalDateTime.now().plusMinutes(5));
            userRepository.editUser(user);
            emailService.sendOtpEmail(user.getEmail(), otpCode);
        }
    }

    public Map<String, Object> refreshAccessToken(String refreshTokenRaw)
    {
        Optional<RefreshToken> tk=refreshTokenService.findByToken(refreshTokenRaw);
        if (tk.isPresent()) {
            RefreshToken token = tk.get();
            refreshTokenService.verifyExpiration(token);
            User user = token.getUser();
            String accessToken = jwtService.generateToken(user);
            return Map.of(
                    "accessToken", accessToken,
                    "userId", user.getId(),
                    "username", user.getUsername()
            );
        }
        else
        {
            throw new RuntimeException("Refresh Token not found");
        }
    }

    @Transactional
    public void logoutUser(String refreshTokenRaw)
    {
        Optional<RefreshToken> tokenOpt = refreshTokenService.findByToken(refreshTokenRaw);
        if (tokenOpt.isPresent())
        {
            refreshTokenService.deleteToken(tokenOpt.get());
        }
    }

    private String generateOTP()
    {
        int otp = 100000 + secureRandom.nextInt(900000);
        return String.valueOf(otp);
    }
}

class UnverifiedAccountException extends RuntimeException
{
    public UnverifiedAccountException(String message) { super(message); }
}
