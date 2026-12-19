package com.durmishd.gymcrm.service;

import com.durmishd.gymcrm.model.Trainee;
import com.durmishd.gymcrm.model.Trainer;

import java.util.List;
import java.util.Set;

public interface TraineeService {
    Trainee create(Trainee trainee);

    Trainee selectByUsername(String username);

    Trainee update(String username, Trainee changes);

    void delete(String username);

    Set<Trainer> updateTrainers(String traineeUsername, List<String> trainerUsernames);
}
