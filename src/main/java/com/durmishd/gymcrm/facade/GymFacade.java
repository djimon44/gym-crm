package com.durmishd.gymcrm.facade;

import com.durmishd.gymcrm.auth.AuthenticationService;
import com.durmishd.gymcrm.auth.Credentials;
import com.durmishd.gymcrm.criteria.TraineeTrainingCriteria;
import com.durmishd.gymcrm.criteria.TrainerTrainingCriteria;
import com.durmishd.gymcrm.model.Trainee;
import com.durmishd.gymcrm.model.Trainer;
import com.durmishd.gymcrm.model.Training;
import com.durmishd.gymcrm.service.TraineeService;
import com.durmishd.gymcrm.service.TrainerService;
import com.durmishd.gymcrm.service.TrainingService;
import com.durmishd.gymcrm.service.UserService;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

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
    private final UserService userService;

    // Only  constructor injection
    public GymFacade(TraineeService traineeService,
                     TrainerService trainerService,
                     TrainingService trainingService,
                     AuthenticationService authenticationService,
                     UserService userService) {
        this.traineeService = traineeService;
        this.trainerService = trainerService;
        this.trainingService = trainingService;
        this.authenticationService = authenticationService;
        this.userService = userService;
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

    public void changeTraineePassword(Credentials credentials, String newPassword) {
        authenticationService.authenticateTrainee(credentials);
        userService.changePassword(credentials.username(), newPassword);
    }

    public void changeTrainerPassword(Credentials credentials, String newPassword) {
        authenticationService.authenticateTrainer(credentials);
        userService.changePassword(credentials.username(), newPassword);
    }

    public void setTraineeActive(Credentials credentials, boolean active) {
        authenticationService.authenticateTrainee(credentials);
        userService.setActive(credentials.username(), active);
    }

    public void setTrainerActive(Credentials credentials, boolean active) {
        authenticationService.authenticateTrainer(credentials);
        userService.setActive(credentials.username(), active);
    }

    public List<Training> getTraineeTrainings(Credentials credentials, TraineeTrainingCriteria criteria) {
        authenticationService.authenticateTrainee(credentials);
        return trainingService.findTraineeTrainings(credentials.username(), criteria);
    }

    public List<Training> getTrainerTrainings(Credentials credentials, TrainerTrainingCriteria criteria) {
        authenticationService.authenticateTrainer(credentials);
        return trainingService.findTrainerTrainings(credentials.username(), criteria);
    }

    public List<Trainer> getUnassignedTrainers(Credentials credentials) {
        authenticationService.authenticateTrainee(credentials);
        return trainerService.findNotAssignedToTrainee(credentials.username());
    }

    public Set<Trainer> updateTraineeTrainers(Credentials credentials, List<String> trainerUsernames) {
        authenticationService.authenticateTrainee(credentials);
        return traineeService.updateTrainers(credentials.username(), trainerUsernames);
    }
}
