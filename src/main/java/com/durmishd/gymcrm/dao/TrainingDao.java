package com.durmishd.gymcrm.dao;

import com.durmishd.gymcrm.criteria.TraineeTrainingCriteria;
import com.durmishd.gymcrm.criteria.TrainerTrainingCriteria;
import com.durmishd.gymcrm.model.Training;

import java.util.List;

public interface TrainingDao {
    Training create(Training training);

    List<Training> findTraineeTrainings(String traineeUsername, TraineeTrainingCriteria criteria);

    List<Training> findTrainerTrainings(String trainerUsername, TrainerTrainingCriteria criteria);
}
