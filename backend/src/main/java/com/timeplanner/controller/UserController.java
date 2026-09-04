package com.timeplanner.controller;

import com.timeplanner.dto.LoginDTO;
import com.timeplanner.dto.RegisterDTO;
import com.timeplanner.dto.UserEditDTO;
import com.timeplanner.model.User;
import com.timeplanner.service.UserServiceInterface;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@CrossOrigin(origins = "http://localhost:5173")
public class UserController
{
    private final UserServiceInterface userService;

    @Autowired
    public UserController(UserServiceInterface userService)
    {
        this.userService=userService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody RegisterDTO dto)
    {
        try
        {
            User newUser=userService.createUserAccount(dto.username(),dto.email(),dto.password());
            return new ResponseEntity<>(newUser, HttpStatus.CREATED);
        }
        catch (IllegalArgumentException e)
        {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginDTO dto)
    {
        try
        {
            User user=userService.login(dto.username(),dto.password());
            return new ResponseEntity<>(user,HttpStatus.OK);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> editUser(@Valid @RequestBody UserEditDTO dto, @PathVariable Long id)
    {
        try
        {
            User user=userService.editUserAccount(id,dto.username(),dto.email(),dto.password());
            return new ResponseEntity<>(user,HttpStatus.OK);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id)
    {
        try
        {
            userService.deleteUserAccount(id);
            return new ResponseEntity<>(HttpStatus.OK);
        }
        catch (RuntimeException e)
        {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.BAD_REQUEST);
        }
    }
}
