package com.durmishd.gymcrm.service;

import com.durmishd.gymcrm.model.Trainee;

public interface TraineeService {
    Trainee create(Trainee trainee);

    Trainee selectByUsername(String username);

    Trainee update(String username, Trainee changes);

    void delete(String username);
}
