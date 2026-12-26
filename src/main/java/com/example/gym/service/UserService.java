package com.example.gym.service;

import com.example.gym.dao.UserDao;
import com.example.gym.entity.User;
import com.example.gym.exception.AuthenticationFailedException;
import com.example.gym.exception.ConflictException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserDao userDao;

    public UserService(UserDao userDao) {
        this.userDao = userDao;
    }

    @Transactional(readOnly = true)
    public User authenticate(String username, String password) {
        log.debug("Authenticating user {}", username);
        return userDao.findByUsername(username)
                .filter(user -> user.getPassword().equals(password))
                .orElseThrow(() -> {
                    log.warn("Failed authentication for user {}", username);
                    return new AuthenticationFailedException("Invalid username or password");
                });
    }

    @Transactional
    public void changePassword(String username, String oldPassword, String newPassword) {
        Validation.requireNotBlank(newPassword, "New password");
        User user = authenticate(username, oldPassword);
        user.setPassword(newPassword);
        log.info("Changed password of user {}", username);
    }

    @Transactional
    public void changeActiveStatus(String username, String password, boolean active) {
        User user = authenticate(username, password);
        if (user.isActive() == active) {
            log.warn("User {} is already {}", username, active ? "active" : "inactive");
            throw new ConflictException("User is already " + (active ? "active" : "inactive"));
        }
        user.setActive(active);
        log.info("User {} is now {}", username, active ? "active" : "inactive");
    }
}
