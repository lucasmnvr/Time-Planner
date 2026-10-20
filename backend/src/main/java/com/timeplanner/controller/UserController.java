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
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController
{
    private final UserServiceInterface userService;

    @Autowired
    public UserController(UserServiceInterface userService)
    {
        this.userService=userService;
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> editUser(@Valid @RequestBody UserEditDTO dto, @PathVariable Long id, Authentication authentication)
    {
        Long loggedInUserId = Long.parseLong(authentication.getName());
        if (!loggedInUserId.equals(id))
        {
            return new ResponseEntity<>("Access denied!", HttpStatus.FORBIDDEN);
        }
        User user=userService.editUserAccount(id,dto.username(),dto.email(),dto.password());
        return new ResponseEntity<>(user,HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id, Authentication authentication)
    {
        Long loggedInUserId = Long.parseLong(authentication.getName());
        if (!loggedInUserId.equals(id))
        {
            return new ResponseEntity<>("Access denied!", HttpStatus.FORBIDDEN);
        }
        userService.deleteUserAccount(id);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
