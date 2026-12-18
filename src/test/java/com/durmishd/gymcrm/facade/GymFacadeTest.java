package com.durmishd.gymcrm.facade;

import com.durmishd.gymcrm.model.Trainee;
import com.durmishd.gymcrm.model.Trainer;
import com.durmishd.gymcrm.model.Training;
import com.durmishd.gymcrm.service.TraineeService;
import com.durmishd.gymcrm.service.TrainerService;
import com.durmishd.gymcrm.service.TrainingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GymFacadeTest {

    @Mock
    private TraineeService traineeService;
    @Mock
    private TrainerService trainerService;
    @Mock
    private TrainingService trainingService;

    private GymFacade facade;

    @BeforeEach
    void setUp() {
        facade = new GymFacade(traineeService, trainerService, trainingService);
    }

    @Test
    void should_delegateToTraineeService_when_createTrainee() {
        Trainee input = new Trainee();
        Trainee created = new Trainee();
        when(traineeService.create(input)).thenReturn(created);

        assertSame(created, facade.createTrainee(input));
        verifyNoInteractions(trainerService, trainingService);
    }

    @Test
    void should_delegateToTraineeService_when_updateTrainee() {
        Trainee input = new Trainee();
        Trainee updated = new Trainee();
        when(traineeService.update(input)).thenReturn(updated);

        assertSame(updated, facade.updateTrainee(input));
    }

    @Test
    void should_delegateToTraineeService_when_deleteTrainee() {
        facade.deleteTrainee("John.Smith");

        verify(traineeService).delete("John.Smith");
    }

    @Test
    void should_delegateToTraineeService_when_getTrainee() {
        Trainee trainee = new Trainee();
        when(traineeService.selectByUsername("John.Smith")).thenReturn(trainee);

        assertSame(trainee, facade.getTrainee("John.Smith"));
    }

    @Test
    void should_delegateToTrainerService_when_createTrainer() {
        Trainer input = new Trainer();
        Trainer created = new Trainer();
        when(trainerService.create(input)).thenReturn(created);

        assertSame(created, facade.createTrainer(input));
        verifyNoInteractions(traineeService, trainingService);
    }

    @Test
    void should_delegateToTrainerService_when_updateTrainer() {
        Trainer input = new Trainer();
        Trainer updated = new Trainer();
        when(trainerService.update(input)).thenReturn(updated);

        assertSame(updated, facade.updateTrainer(input));
    }

    @Test
    void should_delegateToTrainerService_when_getTrainer() {
        Trainer trainer = new Trainer();
        when(trainerService.selectByUsername("Anna.Lee")).thenReturn(trainer);

        assertSame(trainer, facade.getTrainer("Anna.Lee"));
    }

    @Test
    void should_delegateToTrainingService_when_createTraining() {
        Training input = new Training();
        Training created = new Training();
        when(trainingService.create(input)).thenReturn(created);

        assertSame(created, facade.createTraining(input));
        verifyNoInteractions(traineeService, trainerService);
    }
}
