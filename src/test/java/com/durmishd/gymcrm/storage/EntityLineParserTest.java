package com.durmishd.gymcrm.storage;

import com.durmishd.gymcrm.model.Trainee;
import com.durmishd.gymcrm.model.Trainer;
import com.durmishd.gymcrm.model.Training;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EntityLineParserTest {

    @Test
    void should_parseAllFields_when_validTraineeLine() {
        String[] fields = "TRAINEE;1;John;Smith;John.Smith;aB3dE5gH7j;true;1995-03-14;Tbilisi".split(";");

        Trainee trainee = EntityLineParser.toTrainee(fields);

        assertEquals(1L, trainee.getUserId());
        assertEquals("John", trainee.getFirstName());
        assertEquals("Smith", trainee.getLastName());
        assertEquals("John.Smith", trainee.getUsername());
        assertEquals("aB3dE5gH7j", trainee.getPassword());
        assertTrue(trainee.isActive());
        assertEquals(LocalDate.of(1995, 3, 14), trainee.getDateOfBirth());
        assertEquals("Tbilisi", trainee.getAddress());
    }

    @Test
    void should_parseAllFields_when_validTrainerLine() {
        String[] fields = "TRAINER;2;Anna;Lee;Anna.Lee;Qw3rTy5uI8;false;Yoga".split(";");

        Trainer trainer = EntityLineParser.toTrainer(fields);

        assertEquals(2L, trainer.getUserId());
        assertEquals("Anna", trainer.getFirstName());
        assertEquals("Lee", trainer.getLastName());
        assertEquals("Anna.Lee", trainer.getUsername());
        assertEquals("Qw3rTy5uI8", trainer.getPassword());
        assertFalse(trainer.isActive());
        assertEquals("Yoga", trainer.getSpecialization().getName());
    }

    @Test
    void should_parseAllFields_when_validTrainingLine() {
        String[] fields = "TRAINING;7;1;2;Morning Yoga;Yoga;2026-12-01;60".split(";");

        Training training = EntityLineParser.toTraining(fields);

        assertEquals(7L, training.getTrainingId());
        assertEquals(1L, training.getTraineeId());
        assertEquals(2L, training.getTrainerId());
        assertEquals("Morning Yoga", training.getTrainingName());
        assertEquals("Yoga", training.getTrainingType().getName());
        assertEquals(LocalDate.of(2026, 12, 1), training.getTrainingDate());
        assertEquals(Duration.ofMinutes(60), training.getDuration());
    }

    @Test
    void should_throwIllegalArgument_when_traineeLineHasWrongFieldCount() {
        String[] fields = "TRAINEE;1;John;Smith".split(";");

        assertThrows(IllegalArgumentException.class, () -> EntityLineParser.toTrainee(fields));
    }

    @Test
    void should_throwIllegalArgument_when_trainerLineHasWrongFieldCount() {
        String[] fields = "TRAINER;2;Anna;Lee;Anna.Lee;Qw3rTy5uI8;true;Yoga;extra".split(";");

        assertThrows(IllegalArgumentException.class, () -> EntityLineParser.toTrainer(fields));
    }

    @Test
    void should_throwIllegalArgument_when_trainingLineHasWrongFieldCount() {
        String[] fields = "TRAINING;7;1;2".split(";");

        assertThrows(IllegalArgumentException.class, () -> EntityLineParser.toTraining(fields));
    }

    @Test
    void should_throwDateTimeParse_when_traineeBirthDateIsInvalid() {
        String[] fields = "TRAINEE;1;John;Smith;John.Smith;pw;true;14/03/1995;Tbilisi".split(";");

        assertThrows(DateTimeParseException.class, () -> EntityLineParser.toTrainee(fields));
    }

    @Test
    void should_throwDateTimeParse_when_trainingDateIsInvalid() {
        String[] fields = "TRAINING;7;1;2;Morning Yoga;Yoga;2026-13-01;60".split(";");

        assertThrows(DateTimeParseException.class, () -> EntityLineParser.toTraining(fields));
    }

    @Test
    void should_throwNumberFormat_when_idIsNotNumeric() {
        String[] fields = "TRAINER;abc;Anna;Lee;Anna.Lee;pw;true;Yoga".split(";");

        assertThrows(NumberFormatException.class, () -> EntityLineParser.toTrainer(fields));
    }
}
