package com.durmishd.gymcrm.dao;

import com.durmishd.gymcrm.model.Trainee;

import java.util.Optional;

public interface TraineeDao {
    Trainee create(Trainee trainee);

    Optional<Trainee> findByUsername(String username);

    void delete(Trainee trainee);
}
