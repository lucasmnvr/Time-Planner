package com.timeplanner.service;

import com.timeplanner.model.User;

public interface UserServiceInterface
{
    User editUserAccount(Long id, String username, String email, String password) throws RuntimeException, IllegalArgumentException;
    void deleteUserAccount(Long id) throws RuntimeException;
    ///searchUser
    ///addFriend
}
