package com.durmishd.gymcrm.service;

import com.durmishd.gymcrm.criteria.TraineeTrainingCriteria;
import com.durmishd.gymcrm.criteria.TrainerTrainingCriteria;
import com.durmishd.gymcrm.dao.TraineeDao;
import com.durmishd.gymcrm.dao.TrainerDao;
import com.durmishd.gymcrm.dao.TrainingDao;
import com.durmishd.gymcrm.dao.TrainingTypeDao;
import com.durmishd.gymcrm.exceptions.EntityNotFoundException;
import com.durmishd.gymcrm.model.Trainee;
import com.durmishd.gymcrm.model.Trainer;
import com.durmishd.gymcrm.model.Training;
import com.durmishd.gymcrm.model.TrainingType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.durmishd.gymcrm.util.Validation.requireText;

@Service
@Transactional(readOnly = true)
public class TrainingServiceImpl implements TrainingService {
    private static final Logger log = LoggerFactory.getLogger(TrainingServiceImpl.class);
    private TrainingDao trainingDao;
    private TraineeDao traineeDao;
    private TrainerDao trainerDao;
    private TrainingTypeDao trainingTypeDao;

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

    @Autowired
    public void setTrainingTypeDao(TrainingTypeDao trainingTypeDao) {
        this.trainingTypeDao = trainingTypeDao;
    }

    @Override
    @Transactional
    public Training create(String traineeUsername, Training training) {
        requireText(traineeUsername, "Trainee username");
        validateTraining(training);

        Trainee trainee = traineeDao.findByUsername(traineeUsername).orElseThrow(() -> {
            log.warn("Trainee not found with username: {}", traineeUsername);
            return new EntityNotFoundException("Trainee not found with username: " + traineeUsername);
        });
        String trainerUsername = training.getTrainer().getUser().getUsername();
        Trainer trainer = trainerDao.findByUsername(trainerUsername).orElseThrow(() -> {
            log.warn("Trainer not found with username: {}", trainerUsername);
            return new EntityNotFoundException("Trainer not found with username: " + trainerUsername);
        });
        String typeName = training.getTrainingType().getName();
        TrainingType trainingType = trainingTypeDao.findByName(typeName).orElseThrow(() -> {
            log.warn("Training type not found with name: {}", typeName);
            return new EntityNotFoundException("Training type not found with name: " + typeName);
        });

        training.setTrainee(trainee);
        training.setTrainer(trainer);
        training.setTrainingType(trainingType);
        Training createdTraining = trainingDao.create(training);
        log.info("Created training {} for trainee {} with trainer {}",
                createdTraining.getTrainingName(), traineeUsername, trainerUsername);
        return createdTraining;
    }

    @Override
    public List<Training> findTraineeTrainings(String traineeUsername, TraineeTrainingCriteria criteria) {
        requireText(traineeUsername, "Trainee username");
        TraineeTrainingCriteria effective = criteria != null
                ? criteria
                : new TraineeTrainingCriteria(null, null, null, null);
        List<Training> result = trainingDao.findTraineeTrainings(traineeUsername, effective);
        log.debug("Found {} trainings for trainee {}", result.size(), traineeUsername);
        return result;
    }

    @Override
    public List<Training> findTrainerTrainings(String trainerUsername, TrainerTrainingCriteria criteria) {
        requireText(trainerUsername, "Trainer username");
        TrainerTrainingCriteria effective = criteria != null
                ? criteria
                : new TrainerTrainingCriteria(null, null, null, null);
        List<Training> result = trainingDao.findTrainerTrainings(trainerUsername, effective);
        log.debug("Found {} trainings for trainer {}", result.size(), trainerUsername);
        return result;
    }

    private void validateTraining(Training training) {
        if (training == null) {
            throw new IllegalArgumentException("Training cannot be null");
        }
        if (training.getTrainer() == null || training.getTrainer().getUser() == null) {
            throw new IllegalArgumentException("Trainer cannot be null");
        }
        requireText(training.getTrainer().getUser().getUsername(), "Trainer username");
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
    }
}
