package com.durmishd.gymcrm.service;

import com.durmishd.gymcrm.model.Trainer;

import java.util.List;

public interface TrainerService {
    Trainer create(Trainer trainer);

    Trainer selectByUsername(String username);

    Trainer update(String username, Trainer changes);

    List<Trainer> findNotAssignedToTrainee(String traineeUsername);
}
