package com.durmishd.gymcrm.dao;

import com.durmishd.gymcrm.model.Trainee;

import java.util.List;
import java.util.Optional;

public interface TraineeDao {
    Trainee create(Trainee trainee);

    Trainee update(Trainee trainee);

    Optional<Trainee> delete(Long id);

    Optional<Trainee> findById(Long id);

    List<Trainee> findAll();
}
