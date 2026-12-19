package com.durmishd.gymcrm.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TraineeTest {

    private Trainee trainee;
    private Trainer trainer;

    @BeforeEach
    void setUp() {
        trainee = new Trainee();
        trainer = new Trainer();
    }

    @Test
    void should_linkBothSides_when_addTrainer() {
        trainee.addTrainer(trainer);

        assertTrue(trainee.getTrainers().contains(trainer));
        assertTrue(trainer.getTrainees().contains(trainee));
    }

    @Test
    void should_unlinkBothSides_when_removeTrainer() {
        trainee.addTrainer(trainer);

        trainee.removeTrainer(trainer);

        assertFalse(trainee.getTrainers().contains(trainer));
        assertFalse(trainer.getTrainees().contains(trainee));
    }

    @Test
    void should_keepOtherTrainers_when_removeOneTrainer() {
        Trainer other = new Trainer();
        trainee.addTrainer(trainer);
        trainee.addTrainer(other);

        trainee.removeTrainer(trainer);

        assertTrue(trainee.getTrainers().contains(other));
        assertTrue(other.getTrainees().contains(trainee));
        assertFalse(trainee.getTrainers().contains(trainer));
    }
}
