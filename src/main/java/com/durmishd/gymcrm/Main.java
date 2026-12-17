package com.durmishd.gymcrm;

import com.durmishd.gymcrm.config.AppConfig;
import com.durmishd.gymcrm.facade.GymFacade;
import com.durmishd.gymcrm.model.Trainee;
import com.durmishd.gymcrm.model.Trainer;
import com.durmishd.gymcrm.model.Training;
import com.durmishd.gymcrm.model.TrainingType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.time.Duration;
import java.time.LocalDate;

public class Main {
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        try (var context = new AnnotationConfigApplicationContext(AppConfig.class)) {
            GymFacade facade = context.getBean(GymFacade.class);

            log.info("Initial data: {} trainees, {} trainers, {} trainings",
                    facade.getAllTrainees().size(),
                    facade.getAllTrainers().size(),
                    facade.getAllTrainings().size());

            // Create a trainee whose name already exists -> expect username John.Smith2
            Trainee trainee = new Trainee();
            trainee.setFirstName("John");
            trainee.setLastName("Smith");
            trainee.setDateOfBirth(LocalDate.of(2000, 1, 15));
            trainee.setAddress("Tbilisi");
            trainee = facade.createTrainee(trainee);
            log.info("Created trainee: {}", trainee);

            // Create a trainer
            Trainer trainer = new Trainer();
            trainer.setFirstName("Nino");
            trainer.setLastName("Beridze");
            trainer.setSpecialization(new TrainingType("Pilates"));
            trainer = facade.createTrainer(trainer);
            log.info("Created trainer: {}", trainer);

            // Book a training between them
            Training training = new Training();
            training.setTraineeId(trainee.getUserId());
            training.setTrainerId(trainer.getUserId());
            training.setTrainingName("Intro Pilates");
            training.setTrainingType(new TrainingType("Pilates"));
            training.setTrainingDate(LocalDate.now().plusDays(1));
            training.setDuration(Duration.ofMinutes(60));
            training = facade.createTraining(training);
            log.info("Created training: {}", training);

            // Update the trainee's address; username and password must stay the same
            Trainee changes = new Trainee();
            changes.setUserId(trainee.getUserId());
            changes.setFirstName("John");
            changes.setLastName("Smith");
            changes.setDateOfBirth(trainee.getDateOfBirth());
            changes.setAddress("Batumi");
            log.info("Updated trainee: {}", facade.updateTrainee(changes));

            // Delete the trainee and confirm the count went down
            facade.deleteTrainee(trainee.getUserId());
            log.info("Trainees after delete: {}", facade.getAllTrainees().size());
        }
    }
}