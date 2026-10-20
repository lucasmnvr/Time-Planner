package com.timeplanner.service;

import com.timeplanner.model.RefreshToken;
import com.timeplanner.model.User;
import com.timeplanner.repository.RefreshTokenRepositoryInterface;
import com.timeplanner.repository.UserRepositoryInterface;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class RefreshTokenService
{
    @Autowired
    private RefreshTokenRepositoryInterface refreshTokenRepository;
    @Autowired
    private UserRepositoryInterface userRepository;

    public RefreshToken createRefreshToken(Long userId)
    {
        User user = userRepository.getUserById(userId);
        if (user == null) throw new RuntimeException("User not found");
        refreshTokenRepository.deleteByUser(user);
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setToken(UUID.randomUUID().toString());
        refreshToken.setExpiryDate(LocalDateTime.now().plusDays(30));
        return refreshTokenRepository.save(refreshToken);
    }

    public Optional<RefreshToken> findByToken(String token)
    {
        return refreshTokenRepository.findByToken(token);
    }

    public RefreshToken verifyExpiration(RefreshToken token)
    {
        if (token.getExpiryDate().isBefore(LocalDateTime.now()))
        {
            refreshTokenRepository.delete(token);
            throw new RuntimeException("Refresh token was expired. Please make a new signin request.");
        }
        return token;
    }

    public void deleteByUserId(Long userId)
    {
        User user = userRepository.getUserById(userId);
        if (user != null) refreshTokenRepository.deleteByUser(user);
    }

    public void deleteToken(RefreshToken token)
    {
        refreshTokenRepository.delete(token);
    }
}
