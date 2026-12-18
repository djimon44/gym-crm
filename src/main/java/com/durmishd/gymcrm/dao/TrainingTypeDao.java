package com.durmishd.gymcrm.dao;

import com.durmishd.gymcrm.model.TrainingType;

import java.util.List;
import java.util.Optional;

public interface TrainingTypeDao {
    Optional<TrainingType> findByName(String name);
    List<TrainingType> findAll();
}
