package com.timeplanner.service;

import com.timeplanner.model.User;
import com.timeplanner.repository.UserRepositoryInterface;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService implements UserServiceInterface
{
    private final UserRepositoryInterface userRepo;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;

    @Autowired
    public UserService(UserRepositoryInterface userRepo, PasswordEncoder passwordEncoder, RefreshTokenService refreshTokenService)
    {
        this.userRepo=userRepo;
        this.passwordEncoder=passwordEncoder;
        this.refreshTokenService=refreshTokenService;
    }

    @Transactional
    public User editUserAccount(Long id, String username, String email, String password) throws RuntimeException, IllegalArgumentException
    {
        User user=userRepo.getUserById(id);
        if (user==null) throw new RuntimeException("User not found!");
        if (username!=null && !username.isEmpty())
        {
            if(userRepo.isUsernameAvailable(username,id)) user.setUsername(username);
            else throw new IllegalArgumentException("Username already in use!");
        }
        if (email!=null && !email.isEmpty())
        {
            if(userRepo.isEmailAvailable(email,id)) user.setEmail(email);
            else throw new IllegalArgumentException("Email already in use!");
        }
        if (password!=null && !password.isEmpty())
        {
            String hashed=passwordEncoder.encode(password);
            user.setPassword(hashed);
        }
        return userRepo.editUser(user);
    }

    @Transactional
    public void deleteUserAccount(Long id) throws RuntimeException
    {
        User user=userRepo.getUserById(id);
        if (user==null) throw new RuntimeException("User not found!");
        refreshTokenService.deleteByUserId(id);
        userRepo.deleteUser(user);
    }
}
