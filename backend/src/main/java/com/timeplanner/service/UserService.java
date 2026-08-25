package com.timeplanner.service;

import com.timeplanner.model.User;
import com.timeplanner.repository.UserRepositoryInterface;
import jakarta.persistence.NoResultException;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService implements UserServiceInterface
{
    private final UserRepositoryInterface userRepo;

    @Autowired
    public UserService(UserRepositoryInterface userRepo)
    {
        this.userRepo=userRepo;
    }

    public User createUserAccount(String username, String email, String password) throws IllegalArgumentException
    {
        String hashed= BCrypt.hashpw(password,BCrypt.gensalt(12));
        User user=new User(username,email,hashed);
        User aux=userRepo.addUser(user);
        if (aux.getId()!=null) return aux;
        else throw new IllegalArgumentException("Username or email already used!");
    }

    public User login(String username, String password) throws RuntimeException
    {
        try
        {
            User user=userRepo.getUserByUsername(username);
            if (BCrypt.checkpw(password,user.getPassword())) return user;
            else throw new RuntimeException("Invalid credentials!");
        }
        catch (NoResultException e)
        {
            throw new RuntimeException("Invalid credentials!");
        }
    }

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
            String hashed=BCrypt.hashpw(password,BCrypt.gensalt(12));
            user.setPassword(hashed);
        }
        return userRepo.editUser(user);
    }

    public void deleteUserAccount(Long id) throws RuntimeException
    {
        User user=userRepo.getUserById(id);
        if (user==null) throw new RuntimeException("User not found!");
        else userRepo.deleteUser(user);
    }
}
