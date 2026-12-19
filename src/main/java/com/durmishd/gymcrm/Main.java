package com.durmishd.gymcrm;

import com.durmishd.gymcrm.auth.Credentials;
import com.durmishd.gymcrm.config.AppConfig;
import com.durmishd.gymcrm.criteria.TraineeTrainingCriteria;
import com.durmishd.gymcrm.criteria.TrainerTrainingCriteria;
import com.durmishd.gymcrm.facade.GymFacade;
import com.durmishd.gymcrm.model.Trainee;
import com.durmishd.gymcrm.model.Trainer;
import com.durmishd.gymcrm.model.Training;
import com.durmishd.gymcrm.model.TrainingType;
import com.durmishd.gymcrm.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Set;

public class Main {
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        try (var context = new AnnotationConfigApplicationContext(AppConfig.class)) {
            GymFacade facade = context.getBean(GymFacade.class);
            log.info("Application context started");

            // 1. Create profiles: username and password are generated
            Trainer trainer = new Trainer();
            trainer.setUser(user("Nino", "Beridze"));
            trainer.setSpecialization(new TrainingType("Yoga"));
            trainer = facade.createTrainer(trainer);
            Credentials trainerCredentials = credentials(trainer.getUser());
            log.info("Step 1: created trainer {}", trainerCredentials.username());

            Trainee trainee = new Trainee();
            trainee.setUser(user("John", "Smith"));
            trainee.setDateOfBirth(LocalDate.of(2000, 1, 15));
            trainee.setAddress("Tbilisi");
            trainee = facade.createTrainee(trainee);
            Credentials traineeCredentials = credentials(trainee.getUser());
            log.info("Step 2: created trainee {}", traineeCredentials.username());

            // 2. Log in with the generated credentials
            log.info("Step 3: trainee logged in, profile: {}", facade.getTrainee(traineeCredentials));
            log.info("Step 4: trainer logged in, profile: {}", facade.getTrainer(trainerCredentials));

            // 3. Assign the trainer to the trainee
            Set<Trainer> assigned = facade.updateTraineeTrainers(traineeCredentials, List.of(trainerCredentials.username()));
            log.info("Step 5: trainee {} now has trainers {}", traineeCredentials.username(), usernames(assigned));

            // 4. Add a training
            Training training = new Training();
            Trainer trainerRef = new Trainer();
            trainerRef.setUser(new User());
            trainerRef.getUser().setUsername(trainerCredentials.username());
            training.setTrainer(trainerRef);
            training.setTrainingType(new TrainingType("Yoga"));
            training.setTrainingName("Morning Yoga");
            training.setTrainingDate(LocalDate.now().plusDays(1));
            training.setDurationMinutes(60);
            log.info("Step 6: added training {}", facade.createTraining(traineeCredentials, training));

            // 5. Search the trainee's trainings within a date range
            TraineeTrainingCriteria nextWeek = new TraineeTrainingCriteria(
                    LocalDate.now(), LocalDate.now().plusDays(7), null, null);
            List<Training> traineeTrainings = facade.getTraineeTrainings(traineeCredentials, nextWeek);
            log.info("Step 7: trainee trainings in the next 7 days: {}", traineeTrainings.size());
            traineeTrainings.forEach(t -> log.info("  {} with trainer {}, type {}",
                    t, t.getTrainer().getUser().getUsername(), t.getTrainingType().getName()));

            // 6. Trainers not assigned to this trainee
            List<Trainer> unassigned = facade.getUnassignedTrainers(traineeCredentials);
            log.info("Step 8: active trainers not assigned to {}: {}", traineeCredentials.username(), usernames(unassigned));

            // 7. Change the trainee's password and log in with the new one
            String newPassword = "N3w-Secret-" + System.nanoTime();
            facade.changeTraineePassword(traineeCredentials, newPassword);
            traineeCredentials = new Credentials(traineeCredentials.username(), newPassword);
            facade.getTrainee(traineeCredentials);
            log.info("Step 9: trainee {} changed password and logged in with the new one", traineeCredentials.username());

            // 8. Deactivate, then activate the trainee
            facade.setTraineeActive(traineeCredentials, false);
            log.info("Step 10: trainee active = {}", facade.getTrainee(traineeCredentials).getUser().isActive());
            facade.setTraineeActive(traineeCredentials, true);
            log.info("Step 11: trainee active = {}", facade.getTrainee(traineeCredentials).getUser().isActive());

            // 9. Delete the trainee: its trainings are deleted with it
            TrainerTrainingCriteria allTrainings = new TrainerTrainingCriteria(null, null, null, null);
            log.info("Step 12: trainer trainings before delete: {}",
                    facade.getTrainerTrainings(trainerCredentials, allTrainings).size());
            facade.deleteTrainee(traineeCredentials);
            log.info("Step 13: deleted trainee {}; trainer trainings after delete: {}", traineeCredentials.username(),
                    facade.getTrainerTrainings(trainerCredentials, allTrainings).size());
        }
    }

    private static User user(String firstName, String lastName) {
        User user = new User();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        return user;
    }

    private static Credentials credentials(User user) {
        return new Credentials(user.getUsername(), user.getPassword());
    }

    private static List<String> usernames(Collection<Trainer> trainers) {
        return trainers.stream().map(t -> t.getUser().getUsername()).toList();
    }
}
