package com.durmishd.gymcrm.service;

import com.durmishd.gymcrm.model.Training;

public interface TrainingService {
    Training create(String traineeUsername, Training training);
}
