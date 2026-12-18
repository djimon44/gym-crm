package com.durmishd.gymcrm.util;

import com.durmishd.gymcrm.dao.TraineeDao;
import com.durmishd.gymcrm.dao.TrainerDao;
import com.durmishd.gymcrm.model.Trainee;
import com.durmishd.gymcrm.model.Trainer;
import com.durmishd.gymcrm.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsernameGeneratorImplTest {

    @Mock
    private TraineeDao traineeDao;
    @Mock
    private TrainerDao trainerDao;

    private UsernameGeneratorImpl generator;

    @BeforeEach
    void setUp() {
        generator = new UsernameGeneratorImpl();
        generator.setTraineeDao(traineeDao);
        generator.setTrainerDao(trainerDao);
    }

    @Test
    void should_returnBase_when_baseIsFree() {
        assertEquals("John.Smith", UsernameGeneratorImpl.generateUnique("John.Smith", Set.of("Anna.Lee")));
    }

    @Test
    void should_returnBase_when_takenSetIsEmpty() {
        assertEquals("John.Smith", UsernameGeneratorImpl.generateUnique("John.Smith", Set.of()));
    }

    @Test
    void should_appendSuffix1_when_onlyBaseIsTaken() {
        assertEquals("John.Smith1", UsernameGeneratorImpl.generateUnique("John.Smith", Set.of("John.Smith")));
    }

    @Test
    void should_appendNextFreeSuffix_when_baseAndSuffix1AreTaken() {
        String result = UsernameGeneratorImpl.generateUnique("John.Smith", Set.of("John.Smith", "John.Smith1"));

        assertEquals("John.Smith2", result);
    }

    @Test
    void should_returnFirstName_dot_lastName_when_noUsersExist() {
        when(traineeDao.findAll()).thenReturn(List.of());
        when(trainerDao.findAll()).thenReturn(List.of());

        assertEquals("John.Smith", generator.generateUsername("John", "Smith"));
    }

    @Test
    void should_treatTraineeAndTrainerUsernamesAsTaken_when_bothDaosContainMatches() {
        when(traineeDao.findAll()).thenReturn(List.of(trainee("John.Smith")));
        when(trainerDao.findAll()).thenReturn(List.of(trainer("John.Smith1")));

        assertEquals("John.Smith2", generator.generateUsername("John", "Smith"));
    }

    @Test
    void should_treatTrainerUsernameAsTaken_when_onlyTrainerHasBase() {
        when(traineeDao.findAll()).thenReturn(List.of());
        when(trainerDao.findAll()).thenReturn(List.of(trainer("John.Smith")));

        assertEquals("John.Smith1", generator.generateUsername("John", "Smith"));
    }

    private static Trainee trainee(String username) {
        Trainee trainee = new Trainee();
        trainee.setUser(user(username));
        return trainee;
    }

    private static Trainer trainer(String username) {
        Trainer trainer = new Trainer();
        trainer.setUser(user(username));
        return trainer;
    }

    private static User user(String username) {
        User user = new User();
        user.setUsername(username);
        return user;
    }
}
