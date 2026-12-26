package com.example.gym.service;

import com.example.gym.dao.UserDao;
import com.example.gym.entity.User;
import com.example.gym.exception.AuthenticationFailedException;
import com.example.gym.exception.ConflictException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock
    private UserDao userDao;
    @InjectMocks
    private UserService service;

    private User user(String username, String password, boolean active) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setActive(active);
        return user;
    }

    @Test
    void authenticateReturnsUserForValidCredentials() {
        User user = user("john", "secret", true);
        when(userDao.findByUsername("john")).thenReturn(Optional.of(user));

        assertSame(user, service.authenticate("john", "secret"));
    }

    @Test
    void authenticateRejectsWrongPassword() {
        when(userDao.findByUsername("john")).thenReturn(Optional.of(user("john", "secret", true)));

        assertThrows(AuthenticationFailedException.class, () -> service.authenticate("john", "wrong"));
    }

    @Test
    void authenticateRejectsUnknownUser() {
        when(userDao.findByUsername("ghost")).thenReturn(Optional.empty());

        assertThrows(AuthenticationFailedException.class, () -> service.authenticate("ghost", "secret"));
    }

    @Test
    void changePasswordStoresNewPassword() {
        User user = user("john", "secret", true);
        when(userDao.findByUsername("john")).thenReturn(Optional.of(user));

        service.changePassword("john", "secret", "newSecret");

        assertEquals("newSecret", user.getPassword());
    }

    @Test
    void changePasswordKeepsOldPasswordWhenOldPasswordIsWrong() {
        User user = user("john", "secret", true);
        when(userDao.findByUsername("john")).thenReturn(Optional.of(user));

        assertThrows(AuthenticationFailedException.class,
                () -> service.changePassword("john", "wrong", "newSecret"));
        assertEquals("secret", user.getPassword());
    }

    @Test
    void changePasswordRejectsBlankNewPassword() {
        assertThrows(IllegalArgumentException.class, () -> service.changePassword("john", "secret", " "));
    }

    @Test
    void changeActiveStatusActivatesInactiveUser() {
        User user = user("john", "secret", false);
        when(userDao.findByUsername("john")).thenReturn(Optional.of(user));

        service.changeActiveStatus("john", "secret", true);

        assertTrue(user.isActive());
    }

    @Test
    void changeActiveStatusDeactivatesActiveUser() {
        User user = user("john", "secret", true);
        when(userDao.findByUsername("john")).thenReturn(Optional.of(user));

        service.changeActiveStatus("john", "secret", false);

        assertFalse(user.isActive());
    }

    @Test
    void changeActiveStatusIsNotIdempotent() {
        User user = user("john", "secret", true);
        when(userDao.findByUsername("john")).thenReturn(Optional.of(user));

        assertThrows(ConflictException.class, () -> service.changeActiveStatus("john", "secret", true));
        assertTrue(user.isActive());
    }
}
