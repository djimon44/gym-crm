package com.durmishd.gymcrm.service;

import com.durmishd.gymcrm.model.Trainer;

public interface TrainerService {
    Trainer create(Trainer trainer);

    Trainer selectByUsername(String username);

    Trainer update(String username, Trainer changes);
}
