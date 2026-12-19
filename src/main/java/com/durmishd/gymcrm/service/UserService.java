package com.durmishd.gymcrm.service;

public interface UserService {
    void changePassword(String username, String newPassword);

    void setActive(String username, boolean active);
}
