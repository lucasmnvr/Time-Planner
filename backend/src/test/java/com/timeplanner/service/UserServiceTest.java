package com.timeplanner.service;

import com.timeplanner.model.User;
import com.timeplanner.repository.UserRepositoryInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mindrot.jbcrypt.BCrypt;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest
{
    @Mock
    private UserRepositoryInterface userRepo;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private RefreshTokenService refreshTokenService;
    @InjectMocks
    private UserService userService;

    private User mockUser;
    private final long USER_ID=1L;
    private final String newUsername="sumudicamarius";
    private final String newEmail="cfrcluj1907@gmail.com";
    private final String newPassword="1907";

    @BeforeEach
    void setUp()
    {
        mockUser=new User();
        mockUser.setId(USER_ID);
        mockUser.setUsername("lucasmanevra");
        mockUser.setEmail("test@gmail.com");
        mockUser.setPassword("haidecfr");
    }

    @Test
    void editUserAccount_UserNotFound_ThrowsException()
    {
        when(userRepo.getUserById(USER_ID)).thenReturn(null);
        RuntimeException exp=assertThrows(RuntimeException.class, () -> userService.editUserAccount(USER_ID, null, null, null));
        assertEquals("User not found!", exp.getMessage());
    }

    @Test
    void editUserAccount_EditUsername_UpdatesAndReturns()
    {
        when(userRepo.getUserById(USER_ID)).thenReturn(mockUser);
        when(userRepo.isUsernameAvailable(newUsername,USER_ID)).thenReturn(true);
        when(userRepo.editUser(any(User.class))).thenReturn(mockUser);
        User result=userService.editUserAccount(USER_ID,newUsername,null,null);
        assertEquals(newUsername,result.getUsername());
        verify(userRepo, times(1)).editUser(mockUser);
    }

    @Test
    void editUserAccount_EditUsername_UsernameAlreadyUsed()
    {
        when(userRepo.getUserById(USER_ID)).thenReturn(mockUser);
        when(userRepo.isUsernameAvailable(newUsername,USER_ID)).thenReturn(false);
        IllegalArgumentException exp=assertThrows(IllegalArgumentException.class, () -> userService.editUserAccount(USER_ID, newUsername, null, null));
        assertEquals("Username already in use!",exp.getMessage());
    }

    @Test
    void editUserAccount_EditEmail_UpdatesAndReturns()
    {
        when(userRepo.getUserById(USER_ID)).thenReturn(mockUser);
        when(userRepo.isEmailAvailable(newEmail,USER_ID)).thenReturn(true);
        when(userRepo.editUser(any(User.class))).thenReturn(mockUser);
        User result=userService.editUserAccount(USER_ID,null,newEmail,null);
        assertEquals(newEmail,result.getEmail());
        verify(userRepo, times(1)).editUser(mockUser);
    }

    @Test
    void editUserAccount_EditEmail_EmailAlreadyUsed()
    {
        when(userRepo.getUserById(USER_ID)).thenReturn(mockUser);
        when(userRepo.isEmailAvailable(newEmail,USER_ID)).thenReturn(false);
        IllegalArgumentException exp=assertThrows(IllegalArgumentException.class, () -> userService.editUserAccount(USER_ID, null, newEmail, null));
        assertEquals("Email already in use!",exp.getMessage());
    }

    @Test
    void editUserAccount_EditPassword_UpdatesAndReturns()
    {
        when(userRepo.getUserById(USER_ID)).thenReturn(mockUser);
        when(passwordEncoder.encode(newPassword)).thenReturn(BCrypt.hashpw(newPassword, BCrypt.gensalt()));
        when(userRepo.editUser(any(User.class))).thenReturn(mockUser);
        User result=userService.editUserAccount(USER_ID,null,null,newPassword);
        assertTrue(BCrypt.checkpw(newPassword, result.getPassword()), "Hash-ul generat nu este valid pentru parola dată!");
        verify(userRepo, times(1)).editUser(mockUser);
    }

    @Test
    void deleteUserAccount_UserNotFound_ThrowsException()
    {
        when(userRepo.getUserById(USER_ID)).thenReturn(null);
        RuntimeException exp=assertThrows(RuntimeException.class, () -> userService.deleteUserAccount(USER_ID));
        assertEquals("User not found!", exp.getMessage());
    }

    @Test
    void deleteUserAccount_Success_DeletesUser()
    {
        when(userRepo.getUserById(USER_ID)).thenReturn(mockUser);
        userService.deleteUserAccount(USER_ID);
        verify(userRepo, times(1)).deleteUser(mockUser);
    }
}
