package com.durmishd.gymcrm.service;

import com.durmishd.gymcrm.dao.TraineeDao;
import com.durmishd.gymcrm.dao.TrainerDao;
import com.durmishd.gymcrm.dao.TrainingDao;
import com.durmishd.gymcrm.exceptions.EntityNotFoundException;
import com.durmishd.gymcrm.model.Training;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.durmishd.gymcrm.util.Validation.requireText;

@Service
public class TrainingServiceImpl implements TrainingService {
    private static final Logger log = LoggerFactory.getLogger(TrainingServiceImpl.class);
    private TrainingDao trainingDao;
    private TraineeDao traineeDao;
    private TrainerDao trainerDao;

    @Autowired
    public void setTrainingDao(TrainingDao trainingDao) {
        this.trainingDao = trainingDao;
    }

    @Autowired
    public void setTraineeDao(TraineeDao traineeDao) {
        this.traineeDao = traineeDao;
    }

    @Autowired
    public void setTrainerDao(TrainerDao trainerDao) {
        this.trainerDao = trainerDao;
    }

    @Override
    public Training create(Training training) {
        validateTraining(training);
        Training createdTraining = trainingDao.create(training);
        log.info("Created training with id: {}. ", createdTraining.getId());
        return createdTraining;
    }

    @Override
    public Training selectById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Id must not be null");
        }
        Training result = trainingDao.findById(id).orElseThrow(() -> new EntityNotFoundException("Training not found with id: " + id));
        log.debug("Training found with id: {}", id);
        return result;
    }

    @Override
    public List<Training> selectAll() {
        List<Training> result = trainingDao.findAll();
        log.debug("Found {} trainings", result.size());
        return result;
    }

    private void validateTraining(Training training) {
        if (training == null) {
            throw new IllegalArgumentException("Training cannot be null");
        }
        if (training.getTrainee() == null || training.getTrainee().getId() == null) {
            throw new IllegalArgumentException("Trainee ID cannot be null");
        }
        if (training.getTrainer() == null || training.getTrainer().getId() == null) {
            throw new IllegalArgumentException("Trainer ID cannot be null");
        }
        requireText(training.getTrainingName(), "Training name");

        if (training.getTrainingType() == null) {
            throw new IllegalArgumentException("Training type cannot be null");
        }

        if (training.getTrainingDate() == null) {
            throw new IllegalArgumentException("Training date cannot be null");
        }
        if (training.getDurationMinutes() == null || training.getDurationMinutes() <= 0) {
            throw new IllegalArgumentException("Duration is invalid");
        }

        Long traineeId = training.getTrainee().getId();
        if (traineeDao.findById(traineeId).isEmpty()) {
            throw new EntityNotFoundException("Trainee not found with id: " + traineeId);
        }
        Long trainerId = training.getTrainer().getId();
        if (trainerDao.findById(trainerId).isEmpty()) {
            throw new EntityNotFoundException("Trainer not found with id: " + trainerId);
        }
    }
}
