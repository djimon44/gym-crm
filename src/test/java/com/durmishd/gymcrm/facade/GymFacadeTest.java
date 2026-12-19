package com.durmishd.gymcrm.facade;

import com.durmishd.gymcrm.auth.AuthenticationService;
import com.durmishd.gymcrm.auth.Credentials;
import com.durmishd.gymcrm.exceptions.AuthenticationException;
import com.durmishd.gymcrm.model.Trainee;
import com.durmishd.gymcrm.model.Trainer;
import com.durmishd.gymcrm.model.Training;
import com.durmishd.gymcrm.service.TraineeService;
import com.durmishd.gymcrm.service.TrainerService;
import com.durmishd.gymcrm.service.TrainingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GymFacadeTest {

    private static final Credentials TRAINEE_CREDENTIALS = new Credentials("John.Smith", "Pa55w0rd!x");
    private static final Credentials TRAINER_CREDENTIALS = new Credentials("Anna.Lee", "Pa55w0rd!y");

    @Mock
    private TraineeService traineeService;
    @Mock
    private TrainerService trainerService;
    @Mock
    private TrainingService trainingService;
    @Mock
    AuthenticationService authenticationService;

    private GymFacade facade;

    @BeforeEach
    void setUp() {
        facade = new GymFacade(traineeService, trainerService, trainingService, authenticationService);
    }

    @Test
    void should_delegateToTraineeServiceWithoutAuthentication_when_createTrainee() {
        Trainee input = new Trainee();
        Trainee created = new Trainee();
        when(traineeService.create(input)).thenReturn(created);

        assertSame(created, facade.createTrainee(input));
        verifyNoInteractions(authenticationService, trainerService, trainingService);
    }

    @Test
    void should_authenticateThenSelectByCredentialsUsername_when_getTrainee() {
        Trainee trainee = new Trainee();
        when(traineeService.selectByUsername("John.Smith")).thenReturn(trainee);

        assertSame(trainee, facade.getTrainee(TRAINEE_CREDENTIALS));

        InOrder inOrder = inOrder(authenticationService, traineeService);
        inOrder.verify(authenticationService).authenticateTrainee(TRAINEE_CREDENTIALS);
        inOrder.verify(traineeService).selectByUsername("John.Smith");
    }

    @Test
    void should_notCallService_when_getTraineeAuthenticationFails() {
        doThrow(new AuthenticationException("Invalid username or password"))
                .when(authenticationService).authenticateTrainee(TRAINEE_CREDENTIALS);

        assertThrows(AuthenticationException.class, () -> facade.getTrainee(TRAINEE_CREDENTIALS));
        verifyNoInteractions(traineeService);
    }

    @Test
    void should_authenticateThenUpdateByCredentialsUsername_when_updateTrainee() {
        Trainee changes = new Trainee();
        Trainee updated = new Trainee();
        when(traineeService.update("John.Smith", changes)).thenReturn(updated);

        assertSame(updated, facade.updateTrainee(TRAINEE_CREDENTIALS, changes));

        InOrder inOrder = inOrder(authenticationService, traineeService);
        inOrder.verify(authenticationService).authenticateTrainee(TRAINEE_CREDENTIALS);
        inOrder.verify(traineeService).update("John.Smith", changes);
    }

    @Test
    void should_notCallService_when_updateTraineeAuthenticationFails() {
        doThrow(new AuthenticationException("Invalid username or password"))
                .when(authenticationService).authenticateTrainee(TRAINEE_CREDENTIALS);

        assertThrows(AuthenticationException.class, () -> facade.updateTrainee(TRAINEE_CREDENTIALS, new Trainee()));
        verifyNoInteractions(traineeService);
    }

    @Test
    void should_authenticateThenDeleteByCredentialsUsername_when_deleteTrainee() {
        facade.deleteTrainee(TRAINEE_CREDENTIALS);

        InOrder inOrder = inOrder(authenticationService, traineeService);
        inOrder.verify(authenticationService).authenticateTrainee(TRAINEE_CREDENTIALS);
        inOrder.verify(traineeService).delete("John.Smith");
    }

    @Test
    void should_notCallService_when_deleteTraineeAuthenticationFails() {
        doThrow(new AuthenticationException("Invalid username or password"))
                .when(authenticationService).authenticateTrainee(TRAINEE_CREDENTIALS);

        assertThrows(AuthenticationException.class, () -> facade.deleteTrainee(TRAINEE_CREDENTIALS));
        verifyNoInteractions(traineeService);
    }

    @Test
    void should_delegateToTrainerServiceWithoutAuthentication_when_createTrainer() {
        Trainer input = new Trainer();
        Trainer created = new Trainer();
        when(trainerService.create(input)).thenReturn(created);

        assertSame(created, facade.createTrainer(input));
        verifyNoInteractions(authenticationService, traineeService, trainingService);
    }

    @Test
    void should_authenticateThenSelectByCredentialsUsername_when_getTrainer() {
        Trainer trainer = new Trainer();
        when(trainerService.selectByUsername("Anna.Lee")).thenReturn(trainer);

        assertSame(trainer, facade.getTrainer(TRAINER_CREDENTIALS));

        InOrder inOrder = inOrder(authenticationService, trainerService);
        inOrder.verify(authenticationService).authenticateTrainer(TRAINER_CREDENTIALS);
        inOrder.verify(trainerService).selectByUsername("Anna.Lee");
    }

    @Test
    void should_notCallService_when_getTrainerAuthenticationFails() {
        doThrow(new AuthenticationException("Invalid username or password"))
                .when(authenticationService).authenticateTrainer(TRAINER_CREDENTIALS);

        assertThrows(AuthenticationException.class, () -> facade.getTrainer(TRAINER_CREDENTIALS));
        verifyNoInteractions(trainerService);
    }

    @Test
    void should_authenticateThenUpdateByCredentialsUsername_when_updateTrainer() {
        Trainer changes = new Trainer();
        Trainer updated = new Trainer();
        when(trainerService.update("Anna.Lee", changes)).thenReturn(updated);

        assertSame(updated, facade.updateTrainer(TRAINER_CREDENTIALS, changes));

        InOrder inOrder = inOrder(authenticationService, trainerService);
        inOrder.verify(authenticationService).authenticateTrainer(TRAINER_CREDENTIALS);
        inOrder.verify(trainerService).update("Anna.Lee", changes);
    }

    @Test
    void should_notCallService_when_updateTrainerAuthenticationFails() {
        doThrow(new AuthenticationException("Invalid username or password"))
                .when(authenticationService).authenticateTrainer(TRAINER_CREDENTIALS);

        assertThrows(AuthenticationException.class, () -> facade.updateTrainer(TRAINER_CREDENTIALS, new Trainer()));
        verifyNoInteractions(trainerService);
    }

    @Test
    void should_authenticateTraineeThenCreate_when_createTraining() {
        Training input = new Training();
        Training created = new Training();
        when(trainingService.create("John.Smith", input)).thenReturn(created);

        assertSame(created, facade.createTraining(TRAINEE_CREDENTIALS, input));

        InOrder inOrder = inOrder(authenticationService, trainingService);
        inOrder.verify(authenticationService).authenticateTrainee(TRAINEE_CREDENTIALS);
        inOrder.verify(trainingService).create("John.Smith", input);
        verifyNoInteractions(traineeService, trainerService);
    }

    @Test
    void should_notCallService_when_createTrainingAuthenticationFails() {
        doThrow(new AuthenticationException("Invalid username or password"))
                .when(authenticationService).authenticateTrainee(TRAINEE_CREDENTIALS);

        assertThrows(AuthenticationException.class, () -> facade.createTraining(TRAINEE_CREDENTIALS, new Training()));
        verifyNoInteractions(trainingService);
    }
}
