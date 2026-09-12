package com.timeplanner.repository;

import com.timeplanner.model.RefreshToken;
import com.timeplanner.model.User;

import java.util.Optional;

public interface RefreshTokenRepositoryInterface
{
    RefreshToken save(RefreshToken refreshToken);
    Optional<RefreshToken> findByToken(String token);
    void delete(RefreshToken refreshToken);
    void deleteByUser(User user);
}
