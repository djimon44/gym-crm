package com.durmishd.gymcrm.dao;

import com.durmishd.gymcrm.model.Trainee;
import com.durmishd.gymcrm.model.Trainer;
import com.durmishd.gymcrm.model.Training;
import com.durmishd.gymcrm.model.TrainingType;
import com.durmishd.gymcrm.model.User;
import jakarta.persistence.EntityManager;

import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Persists test entities through the EntityManager so DAO tests stay short.
 * Usernames get a global sequence suffix, so they never collide between tests.
 */
class TestData {
    static final String PASSWORD = "Pa55w0rd!x";
    private static final AtomicInteger SEQUENCE = new AtomicInteger();

    private final EntityManager em;

    TestData(EntityManager em) {
        this.em = em;
    }

    Trainee trainee(String firstName) {
        Trainee trainee = new Trainee();
        trainee.setUser(user(firstName, true));
        trainee.setDateOfBirth(LocalDate.of(2000, 1, 15));
        trainee.setAddress("Tbilisi");
        em.persist(trainee);
        return trainee;
    }

    Trainer trainer(String firstName, String specialization) {
        return trainer(firstName, specialization, true);
    }

    Trainer trainer(String firstName, String specialization, boolean active) {
        Trainer trainer = new Trainer();
        trainer.setUser(user(firstName, active));
        trainer.setSpecialization(type(specialization));
        em.persist(trainer);
        return trainer;
    }

    Training training(Trainee trainee, Trainer trainer, String typeName, LocalDate date, String name) {
        Training training = new Training();
        training.setTrainee(trainee);
        training.setTrainer(trainer);
        training.setTrainingType(type(typeName));
        training.setTrainingDate(date);
        training.setTrainingName(name);
        training.setDurationMinutes(60);
        em.persist(training);
        return training;
    }

    TrainingType type(String name) {
        return em.createQuery("select tt from TrainingType tt where tt.name = :name", TrainingType.class)
                .setParameter("name", name)
                .getSingleResult();
    }

    private static User user(String firstName, boolean active) {
        User user = new User();
        user.setFirstName(firstName);
        user.setLastName("Test");
        user.setUsername(firstName + ".Test" + SEQUENCE.incrementAndGet());
        user.setPassword(PASSWORD);
        user.setActive(active);
        return user;
    }
}
