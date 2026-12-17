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

import java.util.List;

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
        facade.deleteTrainee(1L);

        verify(traineeService).delete(1L);
    }

    @Test
    void should_delegateToTraineeService_when_getTrainee() {
        Trainee trainee = new Trainee();
        when(traineeService.selectById(1L)).thenReturn(trainee);

        assertSame(trainee, facade.getTrainee(1L));
    }

    @Test
    void should_delegateToTraineeService_when_getAllTrainees() {
        List<Trainee> all = List.of(new Trainee());
        when(traineeService.selectAll()).thenReturn(all);

        assertSame(all, facade.getAllTrainees());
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
        when(trainerService.selectById(2L)).thenReturn(trainer);

        assertSame(trainer, facade.getTrainer(2L));
    }

    @Test
    void should_delegateToTrainerService_when_getAllTrainers() {
        List<Trainer> all = List.of(new Trainer());
        when(trainerService.selectAll()).thenReturn(all);

        assertSame(all, facade.getAllTrainers());
    }

    @Test
    void should_delegateToTrainingService_when_createTraining() {
        Training input = new Training();
        Training created = new Training();
        when(trainingService.create(input)).thenReturn(created);

        assertSame(created, facade.createTraining(input));
        verifyNoInteractions(traineeService, trainerService);
    }

    @Test
    void should_delegateToTrainingService_when_getTraining() {
        Training training = new Training();
        when(trainingService.selectById(3L)).thenReturn(training);

        assertSame(training, facade.getTraining(3L));
    }

    @Test
    void should_delegateToTrainingService_when_getAllTrainings() {
        List<Training> all = List.of(new Training());
        when(trainingService.selectAll()).thenReturn(all);

        assertSame(all, facade.getAllTrainings());
    }
}
