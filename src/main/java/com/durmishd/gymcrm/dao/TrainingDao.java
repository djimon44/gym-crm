package com.durmishd.gymcrm.dao;

import com.durmishd.gymcrm.model.Training;

import java.util.List;
import java.util.Optional;

public interface TrainingDao {
    Training create(Training training);

    Optional<Training> findById(Long id);

    List<Training> findAll();
}
