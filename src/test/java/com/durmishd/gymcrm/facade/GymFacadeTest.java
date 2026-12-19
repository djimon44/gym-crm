package com.durmishd.gymcrm.facade;

import com.durmishd.gymcrm.auth.AuthenticationService;
import com.durmishd.gymcrm.auth.Credentials;
import com.durmishd.gymcrm.criteria.TraineeTrainingCriteria;
import com.durmishd.gymcrm.criteria.TrainerTrainingCriteria;
import com.durmishd.gymcrm.exceptions.AuthenticationException;
import com.durmishd.gymcrm.model.Trainee;
import com.durmishd.gymcrm.model.Trainer;
import com.durmishd.gymcrm.model.Training;
import com.durmishd.gymcrm.service.TraineeService;
import com.durmishd.gymcrm.service.TrainerService;
import com.durmishd.gymcrm.service.TrainingService;
import com.durmishd.gymcrm.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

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
    @Mock
    private UserService userService;

    private GymFacade facade;

    @BeforeEach
    void setUp() {
        facade = new GymFacade(traineeService, trainerService, trainingService, authenticationService, userService);
    }

    @Test
    void should_delegateToTraineeServiceWithoutAuthentication_when_createTrainee() {
        Trainee input = new Trainee();
        Trainee created = new Trainee();
        when(traineeService.create(input)).thenReturn(created);

        assertSame(created, facade.createTrainee(input));
        verifyNoInteractions(authenticationService, trainerService, trainingService, userService);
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
        verifyNoInteractions(authenticationService, traineeService, trainingService, userService);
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

    @Test
    void should_authenticateTraineeThenChangePassword_when_changeTraineePassword() {
        facade.changeTraineePassword(TRAINEE_CREDENTIALS, "N3wPassw0rd!");

        InOrder inOrder = inOrder(authenticationService, userService);
        inOrder.verify(authenticationService).authenticateTrainee(TRAINEE_CREDENTIALS);
        inOrder.verify(userService).changePassword("John.Smith", "N3wPassw0rd!");
    }

    @Test
    void should_notCallService_when_changeTraineePasswordAuthenticationFails() {
        failTraineeAuthentication();

        assertThrows(AuthenticationException.class, () -> facade.changeTraineePassword(TRAINEE_CREDENTIALS, "N3wPassw0rd!"));
        verifyNoInteractions(userService);
    }

    @Test
    void should_authenticateTrainerThenChangePassword_when_changeTrainerPassword() {
        facade.changeTrainerPassword(TRAINER_CREDENTIALS, "N3wPassw0rd!");

        InOrder inOrder = inOrder(authenticationService, userService);
        inOrder.verify(authenticationService).authenticateTrainer(TRAINER_CREDENTIALS);
        inOrder.verify(userService).changePassword("Anna.Lee", "N3wPassw0rd!");
    }

    @Test
    void should_notCallService_when_changeTrainerPasswordAuthenticationFails() {
        failTrainerAuthentication();

        assertThrows(AuthenticationException.class, () -> facade.changeTrainerPassword(TRAINER_CREDENTIALS, "N3wPassw0rd!"));
        verifyNoInteractions(userService);
    }

    @Test
    void should_authenticateTraineeThenSetActive_when_setTraineeActive() {
        facade.setTraineeActive(TRAINEE_CREDENTIALS, false);

        InOrder inOrder = inOrder(authenticationService, userService);
        inOrder.verify(authenticationService).authenticateTrainee(TRAINEE_CREDENTIALS);
        inOrder.verify(userService).setActive("John.Smith", false);
    }

    @Test
    void should_notCallService_when_setTraineeActiveAuthenticationFails() {
        failTraineeAuthentication();

        assertThrows(AuthenticationException.class, () -> facade.setTraineeActive(TRAINEE_CREDENTIALS, false));
        verifyNoInteractions(userService);
    }

    @Test
    void should_authenticateTrainerThenSetActive_when_setTrainerActive() {
        facade.setTrainerActive(TRAINER_CREDENTIALS, true);

        InOrder inOrder = inOrder(authenticationService, userService);
        inOrder.verify(authenticationService).authenticateTrainer(TRAINER_CREDENTIALS);
        inOrder.verify(userService).setActive("Anna.Lee", true);
    }

    @Test
    void should_notCallService_when_setTrainerActiveAuthenticationFails() {
        failTrainerAuthentication();

        assertThrows(AuthenticationException.class, () -> facade.setTrainerActive(TRAINER_CREDENTIALS, true));
        verifyNoInteractions(userService);
    }

    @Test
    void should_authenticateTraineeThenSearch_when_getTraineeTrainings() {
        TraineeTrainingCriteria criteria = new TraineeTrainingCriteria(LocalDate.of(2026, 1, 1), null, null, null);
        List<Training> found = List.of(new Training());
        when(trainingService.findTraineeTrainings("John.Smith", criteria)).thenReturn(found);

        assertSame(found, facade.getTraineeTrainings(TRAINEE_CREDENTIALS, criteria));

        InOrder inOrder = inOrder(authenticationService, trainingService);
        inOrder.verify(authenticationService).authenticateTrainee(TRAINEE_CREDENTIALS);
        inOrder.verify(trainingService).findTraineeTrainings("John.Smith", criteria);
    }

    @Test
    void should_notCallService_when_getTraineeTrainingsAuthenticationFails() {
        failTraineeAuthentication();

        assertThrows(AuthenticationException.class, () -> facade.getTraineeTrainings(TRAINEE_CREDENTIALS, null));
        verifyNoInteractions(trainingService);
    }

    @Test
    void should_authenticateTrainerThenSearch_when_getTrainerTrainings() {
        TrainerTrainingCriteria criteria = new TrainerTrainingCriteria(null, LocalDate.of(2026, 12, 31), null, null);
        List<Training> found = List.of(new Training());
        when(trainingService.findTrainerTrainings("Anna.Lee", criteria)).thenReturn(found);

        assertSame(found, facade.getTrainerTrainings(TRAINER_CREDENTIALS, criteria));

        InOrder inOrder = inOrder(authenticationService, trainingService);
        inOrder.verify(authenticationService).authenticateTrainer(TRAINER_CREDENTIALS);
        inOrder.verify(trainingService).findTrainerTrainings("Anna.Lee", criteria);
    }

    @Test
    void should_notCallService_when_getTrainerTrainingsAuthenticationFails() {
        failTrainerAuthentication();

        assertThrows(AuthenticationException.class, () -> facade.getTrainerTrainings(TRAINER_CREDENTIALS, null));
        verifyNoInteractions(trainingService);
    }

    @Test
    void should_authenticateTraineeThenFindUnassigned_when_getUnassignedTrainers() {
        List<Trainer> unassigned = List.of(new Trainer());
        when(trainerService.findNotAssignedToTrainee("John.Smith")).thenReturn(unassigned);

        assertSame(unassigned, facade.getUnassignedTrainers(TRAINEE_CREDENTIALS));

        InOrder inOrder = inOrder(authenticationService, trainerService);
        inOrder.verify(authenticationService).authenticateTrainee(TRAINEE_CREDENTIALS);
        inOrder.verify(trainerService).findNotAssignedToTrainee("John.Smith");
    }

    @Test
    void should_notCallService_when_getUnassignedTrainersAuthenticationFails() {
        failTraineeAuthentication();

        assertThrows(AuthenticationException.class, () -> facade.getUnassignedTrainers(TRAINEE_CREDENTIALS));
        verifyNoInteractions(trainerService);
    }

    @Test
    void should_authenticateTraineeThenUpdateTrainers_when_updateTraineeTrainers() {
        List<String> usernames = List.of("Anna.Lee");
        Set<Trainer> trainers = Set.of(new Trainer());
        when(traineeService.updateTrainers("John.Smith", usernames)).thenReturn(trainers);

        assertSame(trainers, facade.updateTraineeTrainers(TRAINEE_CREDENTIALS, usernames));

        InOrder inOrder = inOrder(authenticationService, traineeService);
        inOrder.verify(authenticationService).authenticateTrainee(TRAINEE_CREDENTIALS);
        inOrder.verify(traineeService).updateTrainers("John.Smith", usernames);
    }

    @Test
    void should_notCallService_when_updateTraineeTrainersAuthenticationFails() {
        failTraineeAuthentication();

        assertThrows(AuthenticationException.class, () -> facade.updateTraineeTrainers(TRAINEE_CREDENTIALS, List.of("Anna.Lee")));
        verifyNoInteractions(traineeService);
    }

    private void failTraineeAuthentication() {
        doThrow(new AuthenticationException("Invalid username or password"))
                .when(authenticationService).authenticateTrainee(TRAINEE_CREDENTIALS);
    }

    private void failTrainerAuthentication() {
        doThrow(new AuthenticationException("Invalid username or password"))
                .when(authenticationService).authenticateTrainer(TRAINER_CREDENTIALS);
    }
}
