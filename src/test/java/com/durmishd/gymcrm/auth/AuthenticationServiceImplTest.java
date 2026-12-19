package com.durmishd.gymcrm.auth;

import com.durmishd.gymcrm.dao.TraineeDao;
import com.durmishd.gymcrm.dao.TrainerDao;
import com.durmishd.gymcrm.exceptions.AuthenticationException;
import com.durmishd.gymcrm.model.Trainee;
import com.durmishd.gymcrm.model.Trainer;
import com.durmishd.gymcrm.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceImplTest {

    @Mock
    private TraineeDao traineeDao;
    @Mock
    private TrainerDao trainerDao;

    private AuthenticationServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new AuthenticationServiceImpl();
        service.setTraineeDao(traineeDao);
        service.setTrainerDao(trainerDao);
    }

    static Stream<Arguments> incompleteCredentials() {
        return Stream.of(
                Arguments.of((Credentials) null),
                Arguments.of(new Credentials(null, "Pa55w0rd!x")),
                Arguments.of(new Credentials("John.Smith", null)));
    }

    @Test
    void should_pass_when_traineeCredentialsAreCorrect() {
        when(traineeDao.findByUsername("John.Smith")).thenReturn(Optional.of(trainee("John.Smith", "Pa55w0rd!x")));

        assertDoesNotThrow(() -> service.authenticateTrainee(new Credentials("John.Smith", "Pa55w0rd!x")));
    }

    @Test
    void should_throwAuthentication_when_traineePasswordIsWrong() {
        when(traineeDao.findByUsername("John.Smith")).thenReturn(Optional.of(trainee("John.Smith", "Pa55w0rd!x")));

        assertThrows(AuthenticationException.class,
                () -> service.authenticateTrainee(new Credentials("John.Smith", "wrong")));
    }

    @Test
    void should_throwAuthentication_when_traineeUsernameIsUnknown() {
        when(traineeDao.findByUsername("Ghost.User")).thenReturn(Optional.empty());

        assertThrows(AuthenticationException.class,
                () -> service.authenticateTrainee(new Credentials("Ghost.User", "Pa55w0rd!x")));
    }

    @Test
    void should_useSameMessage_when_traineeUsernameUnknownOrPasswordWrong() {
        when(traineeDao.findByUsername("John.Smith")).thenReturn(Optional.of(trainee("John.Smith", "Pa55w0rd!x")));
        when(traineeDao.findByUsername("Ghost.User")).thenReturn(Optional.empty());

        AuthenticationException wrongPassword = assertThrows(AuthenticationException.class,
                () -> service.authenticateTrainee(new Credentials("John.Smith", "wrong")));
        AuthenticationException unknownUser = assertThrows(AuthenticationException.class,
                () -> service.authenticateTrainee(new Credentials("Ghost.User", "Pa55w0rd!x")));

        assertEquals(wrongPassword.getMessage(), unknownUser.getMessage());
    }

    @ParameterizedTest
    @MethodSource("incompleteCredentials")
    void should_throwIllegalArgument_when_traineeCredentialsIncomplete(Credentials credentials) {
        assertThrows(IllegalArgumentException.class, () -> service.authenticateTrainee(credentials));
        verifyNoInteractions(traineeDao, trainerDao);
    }

    @Test
    void should_pass_when_trainerCredentialsAreCorrect() {
        when(trainerDao.findByUsername("Anna.Lee")).thenReturn(Optional.of(trainer("Anna.Lee", "Pa55w0rd!y")));

        assertDoesNotThrow(() -> service.authenticateTrainer(new Credentials("Anna.Lee", "Pa55w0rd!y")));
    }

    @Test
    void should_throwAuthentication_when_trainerPasswordIsWrong() {
        when(trainerDao.findByUsername("Anna.Lee")).thenReturn(Optional.of(trainer("Anna.Lee", "Pa55w0rd!y")));

        assertThrows(AuthenticationException.class,
                () -> service.authenticateTrainer(new Credentials("Anna.Lee", "wrong")));
    }

    @Test
    void should_throwAuthentication_when_trainerUsernameIsUnknown() {
        when(trainerDao.findByUsername("Ghost.User")).thenReturn(Optional.empty());

        assertThrows(AuthenticationException.class,
                () -> service.authenticateTrainer(new Credentials("Ghost.User", "Pa55w0rd!y")));
    }

    @Test
    void should_useSameMessage_when_trainerUsernameUnknownOrPasswordWrong() {
        when(trainerDao.findByUsername("Anna.Lee")).thenReturn(Optional.of(trainer("Anna.Lee", "Pa55w0rd!y")));
        when(trainerDao.findByUsername("Ghost.User")).thenReturn(Optional.empty());

        AuthenticationException wrongPassword = assertThrows(AuthenticationException.class,
                () -> service.authenticateTrainer(new Credentials("Anna.Lee", "wrong")));
        AuthenticationException unknownUser = assertThrows(AuthenticationException.class,
                () -> service.authenticateTrainer(new Credentials("Ghost.User", "Pa55w0rd!y")));

        assertEquals(wrongPassword.getMessage(), unknownUser.getMessage());
    }

    @ParameterizedTest
    @MethodSource("incompleteCredentials")
    void should_throwIllegalArgument_when_trainerCredentialsIncomplete(Credentials credentials) {
        assertThrows(IllegalArgumentException.class, () -> service.authenticateTrainer(credentials));
        verifyNoInteractions(traineeDao, trainerDao);
    }

    private static Trainee trainee(String username, String password) {
        Trainee trainee = new Trainee();
        trainee.setUser(user(username, password));
        return trainee;
    }

    private static Trainer trainer(String username, String password) {
        Trainer trainer = new Trainer();
        trainer.setUser(user(username, password));
        return trainer;
    }

    private static User user(String username, String password) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        return user;
    }
}
