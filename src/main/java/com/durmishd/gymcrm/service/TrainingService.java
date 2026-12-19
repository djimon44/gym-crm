package com.durmishd.gymcrm.service;

import com.durmishd.gymcrm.criteria.TraineeTrainingCriteria;
import com.durmishd.gymcrm.criteria.TrainerTrainingCriteria;
import com.durmishd.gymcrm.model.Training;

import java.util.List;

public interface TrainingService {
    Training create(String traineeUsername, Training training);

    List<Training> findTraineeTrainings(String traineeUsername, TraineeTrainingCriteria criteria);

    List<Training> findTrainerTrainings(String trainerUsername, TrainerTrainingCriteria criteria);
}
