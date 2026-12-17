package com.durmishd.gymcrm.service;

import com.durmishd.gymcrm.model.Training;

import java.util.List;

public interface TrainingService {
    Training create(Training training);

    Training selectById(Long id);

    List<Training> selectAll();
}
