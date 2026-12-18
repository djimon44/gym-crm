package com.durmishd.gymcrm.dao;

import com.durmishd.gymcrm.model.User;

import java.util.Optional;

public interface UserDao {
    boolean existsByUsername(String username);

    Optional<User> findByUsername(String username);
}
