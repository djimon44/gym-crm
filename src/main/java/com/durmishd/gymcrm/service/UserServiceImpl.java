package com.durmishd.gymcrm.service;

import com.durmishd.gymcrm.dao.UserDao;
import com.durmishd.gymcrm.exceptions.EntityNotFoundException;
import com.durmishd.gymcrm.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.durmishd.gymcrm.util.Validation.requireText;

@Service
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {
    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);
    static final int MIN_PASSWORD_LENGTH = 10;
    static final int MAX_PASSWORD_LENGTH = 100;

    private UserDao userDao;

    @Autowired
    public void setUserDao(UserDao userDao) {
        this.userDao = userDao;
    }

    @Override
    @Transactional
    public void changePassword(String username, String newPassword) {
        requireText(username, "Username");
        requireText(newPassword, "New password");
        if (newPassword.length() < MIN_PASSWORD_LENGTH || newPassword.length() > MAX_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("New password must be between " + MIN_PASSWORD_LENGTH
                    + " and " + MAX_PASSWORD_LENGTH + " characters long");
        }

        User user = findUser(username);
        if (newPassword.equals(user.getPassword())) {
            throw new IllegalArgumentException("New password must differ from the current one");
        }
        user.setPassword(newPassword);
        log.info("Password changed for user {}", username);
    }

    @Override
    @Transactional
    public void setActive(String username, boolean active) {
        requireText(username, "Username");

        User user = findUser(username);
        if (user.isActive() == active) {
            throw new IllegalStateException("User " + username + " is already " + (active ? "active" : "inactive"));
        }
        user.setActive(active);
        log.info("User {} {}", username, active ? "activated" : "deactivated");
    }

    private User findUser(String username) {
        User user = userDao.findByUsername(username).orElseThrow(() -> {
            log.warn("User not found with username: {}", username);
            return new EntityNotFoundException("User not found with username: " + username);
        });
        log.debug("User found with username: {}", username);
        return user;
    }
}
