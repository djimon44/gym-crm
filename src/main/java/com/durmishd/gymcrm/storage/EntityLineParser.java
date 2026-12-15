package com.durmishd.gymcrm.storage;

import com.durmishd.gymcrm.model.Trainee;
import com.durmishd.gymcrm.model.Trainer;
import com.durmishd.gymcrm.model.Training;
import com.durmishd.gymcrm.model.TrainingType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.time.LocalDate;

public final class EntityLineParser {
    private static final int TRAINEE_FIELD_COUNT = 9;
    private static final int TRAINER_FIELD_COUNT = 8;
    private static final int TRAINING_FIELD_COUNT = 8;

    private EntityLineParser() {}

    public static Trainee toTrainee(String[] fields) {
        requireFieldCount(fields, TRAINEE_FIELD_COUNT, "Trainee");

        var id = Long.parseLong(fields[1]);
        var firstName = fields[2];
        var lastName = fields[3];
        var username = fields[4];
        var password = fields[5];
        var active = Boolean.parseBoolean(fields[6]);
        var birthDate = LocalDate.parse(fields[7]);
        var address = fields[8];

        var trainee = new Trainee();
        trainee.setUserId(id);
        trainee.setFirstName(firstName);
        trainee.setLastName(lastName);
        trainee.setUsername(username);
        trainee.setPassword(password);
        trainee.setActive(active);
        trainee.setDateOfBirth(birthDate);
        trainee.setAddress(address);
        return trainee;
    }

    public static Trainer toTrainer(String[] fields) {
        requireFieldCount(fields, TRAINER_FIELD_COUNT, "Trainer");

        var id = Long.parseLong(fields[1]);
        var firstName = fields[2];
        var lastName = fields[3];
        var username = fields[4];
        var password = fields[5];
        var active = Boolean.parseBoolean(fields[6]);
        var specialization = fields[7];

        var trainer = new Trainer();
        trainer.setUserId(id);
        trainer.setFirstName(firstName);
        trainer.setLastName(lastName);
        trainer.setUsername(username);
        trainer.setPassword(password);
        trainer.setActive(active);
        trainer.setSpecialization(new TrainingType(specialization));
        return trainer;
    }

    public static Training toTraining(String[] fields) {
        requireFieldCount(fields, TRAINING_FIELD_COUNT, "Training");

        var id = Long.parseLong(fields[1]);
        var traineeId = Long.parseLong(fields[2]);
        var trainerId = Long.parseLong(fields[3]);
        var trainingName = fields[4];
        var trainingType = new TrainingType(fields[5]);
        var trainingDate = LocalDate.parse(fields[6]);
        var duration = Duration.ofMinutes(Long.parseLong(fields[7]));

        var training = new Training();
        training.setTrainingId(id);
        training.setTraineeId(traineeId);
        training.setTrainerId(trainerId);
        training.setTrainingName(trainingName);
        training.setTrainingType(trainingType);
        training.setTrainingDate(trainingDate);
        training.setDuration(duration);
        return training;
    }

    private static void requireFieldCount(String[] fields, int expected, String type) {
        if (fields.length != expected) {
            throw new IllegalArgumentException(type + " line must have " + expected + " fields, but has " + fields.length);
        }
    }
}
