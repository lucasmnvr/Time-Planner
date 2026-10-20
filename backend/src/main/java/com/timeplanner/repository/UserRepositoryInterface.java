package com.timeplanner.repository;

import com.timeplanner.model.User;

import java.util.List;
import java.util.Optional;

public interface UserRepositoryInterface
{
    User addUser(User user);
    User editUser(User user);
    void deleteUser(User user);
    Optional<User> getUserByUsername(String username);
    Optional<User> getUserByEmail(String email);
    User getUserById(Long id);
    List<User> getUsers();
    boolean isUsernameAvailable(String username, Long id);
    boolean isEmailAvailable(String email, Long id);
}
