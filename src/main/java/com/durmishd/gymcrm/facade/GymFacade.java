package com.durmishd.gymcrm.facade;

import com.durmishd.gymcrm.auth.AuthenticationService;
import com.durmishd.gymcrm.auth.Credentials;
import com.durmishd.gymcrm.model.Trainee;
import com.durmishd.gymcrm.model.Trainer;
import com.durmishd.gymcrm.model.Training;
import com.durmishd.gymcrm.service.TraineeService;
import com.durmishd.gymcrm.service.TrainerService;
import com.durmishd.gymcrm.service.TrainingService;
import org.springframework.stereotype.Component;

/**
 * Entry point to the gym CRM operations.
 * Every operation except profile creation (createTrainee, createTrainer) requires authentication
 * and acts on the authenticated user: the target username is always taken from the credentials.
 */
@Component
public class GymFacade {
    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final TrainingService trainingService;
    private final AuthenticationService authenticationService;

    // Only  constructor injection
    public GymFacade(TraineeService traineeService,
                     TrainerService trainerService,
                     TrainingService trainingService,
                     AuthenticationService authenticationService) {
        this.traineeService = traineeService;
        this.trainerService = trainerService;
        this.trainingService = trainingService;
        this.authenticationService = authenticationService;
    }

    public Trainee createTrainee(Trainee trainee) {
        return traineeService.create(trainee);
    }

    public Trainee getTrainee(Credentials credentials) {
        authenticationService.authenticateTrainee(credentials);
        return traineeService.selectByUsername(credentials.username());
    }

    public Trainee updateTrainee(Credentials credentials, Trainee changes) {
        authenticationService.authenticateTrainee(credentials);
        return traineeService.update(credentials.username(), changes);
    }

    public void deleteTrainee(Credentials credentials) {
        authenticationService.authenticateTrainee(credentials);
        traineeService.delete(credentials.username());
    }

    public Trainer createTrainer(Trainer trainer) {
        return trainerService.create(trainer);
    }

    public Trainer getTrainer(Credentials credentials) {
        authenticationService.authenticateTrainer(credentials);
        return trainerService.selectByUsername(credentials.username());
    }

    public Trainer updateTrainer(Credentials credentials, Trainer changes) {
        authenticationService.authenticateTrainer(credentials);
        return trainerService.update(credentials.username(), changes);
    }

    public Training createTraining(Credentials credentials, Training training) {
        authenticationService.authenticateTrainee(credentials);
        return trainingService.create(credentials.username(), training);
    }
}
