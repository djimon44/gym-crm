package com.durmishd.gymcrm.util;

import com.durmishd.gymcrm.dao.UserDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.function.Predicate;

@Component
public class UsernameGeneratorImpl implements UsernameGenerator {
    private UserDao userDao;

    @Autowired
    public void setUserDao(UserDao userDao) {
        this.userDao = userDao;
    }

    @Override
    public String generateUsername(String firstName, String lastName) {
        return generateUnique(firstName + "." + lastName, userDao::existsByUsername);
    }

    static String generateUnique(String base, Predicate<String> isTaken) {
        if (!isTaken.test(base)) {
            return base;
        }
        int i = 1;
        while (isTaken.test(base + i)) {
            i++;
        }
        return base + i;
    }
}
