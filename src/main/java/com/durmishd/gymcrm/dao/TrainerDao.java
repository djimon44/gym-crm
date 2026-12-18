package com.durmishd.gymcrm.dao;

import com.durmishd.gymcrm.model.Trainer;

import java.util.List;
import java.util.Optional;

public interface TrainerDao {
    Trainer create(Trainer trainer);

    Optional<Trainer> findByUsername(String username);

    List<Trainer> findByUsernames(List<String> usernames);

    List<Trainer> findNotAssignedToTrainee(String traineeUsername);
}
