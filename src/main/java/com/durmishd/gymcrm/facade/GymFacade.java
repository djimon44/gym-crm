package com.durmishd.gymcrm.facade;

import com.durmishd.gymcrm.model.Trainee;
import com.durmishd.gymcrm.model.Trainer;
import com.durmishd.gymcrm.model.Training;
import com.durmishd.gymcrm.service.TraineeService;
import com.durmishd.gymcrm.service.TrainerService;
import com.durmishd.gymcrm.service.TrainingService;
import org.springframework.stereotype.Component;

@Component
public class GymFacade {
    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final TrainingService trainingService;

    // Only  constructor injection
    public GymFacade(TraineeService traineeService,
                     TrainerService trainerService,
                     TrainingService trainingService) {
        this.traineeService = traineeService;
        this.trainerService = trainerService;
        this.trainingService = trainingService;
    }

    public Trainee createTrainee(Trainee trainee) {
        return traineeService.create(trainee);
    }

    public Trainee getTrainee(String username) {
        return traineeService.selectByUsername(username);
    }

    public Trainee updateTrainee(Trainee trainee) {
        return traineeService.update(trainee);
    }

    public void deleteTrainee(String username) {
        traineeService.delete(username);
    }

    public Trainer createTrainer(Trainer trainer) {
        return trainerService.create(trainer);
    }

    public Trainer getTrainer(String username) {
        return trainerService.selectByUsername(username);
    }

    public Trainer updateTrainer(Trainer trainer) {
        return trainerService.update(trainer);
    }

    public Training createTraining(Training training) {
        return trainingService.create(training);
    }
}
