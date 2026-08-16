package com.timeplanner.service;

import com.timeplanner.model.User;

public interface UserServiceInterface
{
    User createUserAccount(String username, String email, String password) throws IllegalArgumentException;
    User login(String username,String password) throws RuntimeException;
    User editUserAccount(Long id, String username, String email, String password);
    void deleteUserAccount(Long id);
    ///searchUser
    ///addFriend
}
