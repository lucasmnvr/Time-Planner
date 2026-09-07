package com.timeplanner.repository;

import com.timeplanner.model.User;

import java.util.List;

public interface UserRepositoryInterface
{
    User addUser(User user);
    User editUser(User user);
    void deleteUser(User user);
    User getUserByUsername(String username);
    User getUserByEmail(String email);
    User getUserById(Long id);
    List<User> getUsers();
    boolean isUsernameAvailable(String username, Long id);
    boolean isEmailAvailable(String email, Long id);
}
