package com.durmishd.gymcrm.dao;

import com.durmishd.gymcrm.config.AppConfig;
import com.durmishd.gymcrm.criteria.TraineeTrainingCriteria;
import com.durmishd.gymcrm.criteria.TrainerTrainingCriteria;
import com.durmishd.gymcrm.model.Trainee;
import com.durmishd.gymcrm.model.Trainer;
import com.durmishd.gymcrm.model.Training;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceUnitUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Data set (dates in 2026):
 * John: "Fitness Jan" (Mark, Fitness, 01-05), "Stretching Feb" (Anna, Stretching, 02-20), "Yoga Mar" (Anna, Yoga, 03-10)
 * Mary: "Mary Yoga Feb" (Anna, Yoga, 02-01)
 * Trainings are inserted out of date order so the ordering assertion means something.
 */
@SpringJUnitConfig(AppConfig.class)
@Transactional
class TrainingDaoImplTest {

    @Autowired
    private TrainingDao trainingDao;
    @PersistenceContext
    private EntityManager em;

    private String john;
    private String anna;

    @BeforeEach
    void setUp() {
        TestData data = new TestData(em);
        Trainee johnTrainee = data.trainee("John");
        Trainee mary = data.trainee("Mary");
        Trainer annaTrainer = data.trainer("Anna", "Yoga");
        Trainer mark = data.trainer("Mark", "Fitness");
        data.training(johnTrainee, annaTrainer, "Yoga", LocalDate.of(2026, 3, 10), "Yoga Mar");
        data.training(johnTrainee, mark, "Fitness", LocalDate.of(2026, 1, 5), "Fitness Jan");
        data.training(johnTrainee, annaTrainer, "Stretching", LocalDate.of(2026, 2, 20), "Stretching Feb");
        data.training(mary, annaTrainer, "Yoga", LocalDate.of(2026, 2, 1), "Mary Yoga Feb");
        john = johnTrainee.getUser().getUsername();
        anna = annaTrainer.getUser().getUsername();
        em.flush();
        em.clear();
    }

    @Test
    void should_persistTraining_when_create() {
        TestData data = new TestData(em);
        Training training = new Training();
        training.setTrainee(data.trainee("Leo"));
        training.setTrainer(data.trainer("Eka", "Zumba"));
        training.setTrainingType(data.type("Zumba"));
        training.setTrainingName("Zumba Party");
        training.setTrainingDate(LocalDate.of(2026, 5, 1));
        training.setDurationMinutes(45);

        Training result = trainingDao.create(training);
        em.flush();
        em.clear();

        assertNotNull(result.getId());
        Training stored = em.find(Training.class, result.getId());
        assertEquals("Zumba Party", stored.getTrainingName());
        assertEquals(45, stored.getDurationMinutes());
    }

    // ---- trainee search

    @Test
    void should_returnAllOwnTrainingsOrderedByDate_when_findTraineeTrainingsWithoutFilters() {
        List<Training> result = trainingDao.findTraineeTrainings(john, traineeCriteria(null, null, null, null));

        assertEquals(List.of("Fitness Jan", "Stretching Feb", "Yoga Mar"), names(result));
    }

    @Test
    void should_returnTrainingsOnOrAfterFrom_when_findTraineeTrainingsWithFrom() {
        List<Training> result = trainingDao.findTraineeTrainings(john,
                traineeCriteria(LocalDate.of(2026, 2, 20), null, null, null));

        assertEquals(List.of("Stretching Feb", "Yoga Mar"), names(result));
    }

    @Test
    void should_returnTrainingsOnOrBeforeTo_when_findTraineeTrainingsWithTo() {
        List<Training> result = trainingDao.findTraineeTrainings(john,
                traineeCriteria(null, LocalDate.of(2026, 2, 20), null, null));

        assertEquals(List.of("Fitness Jan", "Stretching Feb"), names(result));
    }

    @Test
    void should_returnTrainerTrainings_when_findTraineeTrainingsWithTrainerName() {
        List<Training> result = trainingDao.findTraineeTrainings(john, traineeCriteria(null, null, "Anna", null));

        assertEquals(List.of("Stretching Feb", "Yoga Mar"), names(result));
    }

    @Test
    void should_returnTypeTrainings_when_findTraineeTrainingsWithTrainingType() {
        List<Training> result = trainingDao.findTraineeTrainings(john, traineeCriteria(null, null, null, "Yoga"));

        assertEquals(List.of("Yoga Mar"), names(result));
    }

    @Test
    void should_applyAllFilters_when_findTraineeTrainingsWithAllCriteria() {
        List<Training> result = trainingDao.findTraineeTrainings(john,
                traineeCriteria(LocalDate.of(2026, 2, 1), LocalDate.of(2026, 3, 31), "Anna", "Stretching"));

        assertEquals(List.of("Stretching Feb"), names(result));
    }

    @Test
    void should_returnEmpty_when_findTraineeTrainingsForUnknownTrainee() {
        assertTrue(trainingDao.findTraineeTrainings("Ghost.User", traineeCriteria(null, null, null, null)).isEmpty());
    }

    @Test
    void should_initializeRelations_when_findTraineeTrainings() {
        List<Training> result = trainingDao.findTraineeTrainings(john, traineeCriteria(null, null, null, null));

        assertFalse(result.isEmpty());
        result.forEach(this::assertRelationsLoaded);
    }

    // ---- trainer search

    @Test
    void should_returnAllOwnTrainingsOrderedByDate_when_findTrainerTrainingsWithoutFilters() {
        List<Training> result = trainingDao.findTrainerTrainings(anna, trainerCriteria(null, null, null, null));

        assertEquals(List.of("Mary Yoga Feb", "Stretching Feb", "Yoga Mar"), names(result));
    }

    @Test
    void should_returnTrainingsOnOrAfterFrom_when_findTrainerTrainingsWithFrom() {
        List<Training> result = trainingDao.findTrainerTrainings(anna,
                trainerCriteria(LocalDate.of(2026, 2, 15), null, null, null));

        assertEquals(List.of("Stretching Feb", "Yoga Mar"), names(result));
    }

    @Test
    void should_returnTrainingsOnOrBeforeTo_when_findTrainerTrainingsWithTo() {
        List<Training> result = trainingDao.findTrainerTrainings(anna,
                trainerCriteria(null, LocalDate.of(2026, 2, 20), null, null));

        assertEquals(List.of("Mary Yoga Feb", "Stretching Feb"), names(result));
    }

    @Test
    void should_returnTraineeTrainings_when_findTrainerTrainingsWithTraineeName() {
        List<Training> result = trainingDao.findTrainerTrainings(anna, trainerCriteria(null, null, "Mary", null));

        assertEquals(List.of("Mary Yoga Feb"), names(result));
    }

    @Test
    void should_returnTypeTrainings_when_findTrainerTrainingsWithTrainingType() {
        List<Training> result = trainingDao.findTrainerTrainings(anna, trainerCriteria(null, null, null, "Yoga"));

        assertEquals(List.of("Mary Yoga Feb", "Yoga Mar"), names(result));
    }

    @Test
    void should_applyAllFilters_when_findTrainerTrainingsWithAllCriteria() {
        List<Training> result = trainingDao.findTrainerTrainings(anna,
                trainerCriteria(LocalDate.of(2026, 2, 1), LocalDate.of(2026, 2, 28), "John", "Stretching"));

        assertEquals(List.of("Stretching Feb"), names(result));
    }

    @Test
    void should_returnEmpty_when_findTrainerTrainingsForUnknownTrainer() {
        assertTrue(trainingDao.findTrainerTrainings("Ghost.User", trainerCriteria(null, null, null, null)).isEmpty());
    }

    @Test
    void should_initializeRelations_when_findTrainerTrainings() {
        List<Training> result = trainingDao.findTrainerTrainings(anna, trainerCriteria(null, null, null, null));

        assertFalse(result.isEmpty());
        result.forEach(this::assertRelationsLoaded);
    }

    private void assertRelationsLoaded(Training training) {
        PersistenceUnitUtil util = em.getEntityManagerFactory().getPersistenceUnitUtil();
        assertTrue(util.isLoaded(training, "trainee"));
        assertTrue(util.isLoaded(training, "trainer"));
        assertTrue(util.isLoaded(training, "trainingType"));
        assertTrue(util.isLoaded(training.getTrainee()));
        assertTrue(util.isLoaded(training.getTrainer()));
        assertTrue(util.isLoaded(training.getTrainingType()));
        assertTrue(util.isLoaded(training.getTrainee(), "user"));
        assertTrue(util.isLoaded(training.getTrainer(), "user"));
    }

    private static TraineeTrainingCriteria traineeCriteria(LocalDate from, LocalDate to, String trainerName, String type) {
        return new TraineeTrainingCriteria(from, to, trainerName, type);
    }

    private static TrainerTrainingCriteria trainerCriteria(LocalDate from, LocalDate to, String traineeName, String type) {
        return new TrainerTrainingCriteria(from, to, traineeName, type);
    }

    private static List<String> names(List<Training> trainings) {
        return trainings.stream().map(Training::getTrainingName).toList();
    }
}
