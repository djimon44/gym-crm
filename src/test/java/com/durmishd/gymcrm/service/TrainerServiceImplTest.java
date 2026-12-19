package com.durmishd.gymcrm.service;

import com.durmishd.gymcrm.dao.TrainerDao;
import com.durmishd.gymcrm.dao.TrainingTypeDao;
import com.durmishd.gymcrm.exceptions.EntityNotFoundException;
import com.durmishd.gymcrm.model.Trainer;
import com.durmishd.gymcrm.model.TrainingType;
import com.durmishd.gymcrm.model.User;
import com.durmishd.gymcrm.util.PasswordGenerator;
import com.durmishd.gymcrm.util.UsernameGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainerServiceImplTest {

    @Mock
    private TrainerDao dao;
    @Mock
    private TrainingTypeDao trainingTypeDao;
    @Mock
    private PasswordGenerator passwordGenerator;
    @Mock
    private UsernameGenerator usernameGenerator;

    private TrainerServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new TrainerServiceImpl();
        service.setTrainerDao(dao);
        service.setTrainingTypeDao(trainingTypeDao);
        service.setPasswordGenerator(passwordGenerator);
        service.setUsernameGenerator(usernameGenerator);
    }

    @Test
    void should_setGeneratedCredentialsAndActivate_when_create() {
        Trainer trainer = trainer(null, "Anna", "Lee");
        trainer.setSpecialization(new TrainingType("Yoga"));
        TrainingType managedYoga = new TrainingType("Yoga");
        when(trainingTypeDao.findByName("Yoga")).thenReturn(Optional.of(managedYoga));
        when(passwordGenerator.generatePassword()).thenReturn("Pa55w0rd!x");
        when(usernameGenerator.generateUsername("Anna", "Lee")).thenReturn("Anna.Lee1");
        when(dao.create(trainer)).thenReturn(trainer);

        Trainer result = service.create(trainer);

        assertSame(trainer, result);
        assertSame(managedYoga, result.getSpecialization());
        assertEquals("Anna.Lee1", result.getUser().getUsername());
        assertEquals("Pa55w0rd!x", result.getUser().getPassword());
        assertTrue(result.getUser().isActive());
        verify(dao).create(trainer);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void should_throwIllegalArgument_when_createWithBlankFirstName(String firstName) {
        Trainer trainer = trainer(null, firstName, "Lee");

        assertThrows(IllegalArgumentException.class, () -> service.create(trainer));
        verify(dao, never()).create(any());
        verifyNoInteractions(passwordGenerator, usernameGenerator);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void should_throwIllegalArgument_when_createWithBlankLastName(String lastName) {
        Trainer trainer = trainer(null, "Anna", lastName);

        assertThrows(IllegalArgumentException.class, () -> service.create(trainer));
        verify(dao, never()).create(any());
        verifyNoInteractions(passwordGenerator, usernameGenerator);
    }

    @Test
    void should_throwIllegalArgument_when_createWithNull() {
        assertThrows(IllegalArgumentException.class, () -> service.create(null));
        verifyNoInteractions(dao, passwordGenerator, usernameGenerator);
    }

    @Test
    void should_keepUsernameAndPassword_when_update() {
        Trainer existing = trainer("Anna.Lee", "Anna", "Lee");
        existing.getUser().setPassword("oldPass123");
        existing.setSpecialization(new TrainingType("Yoga"));
        when(dao.findByUsername("Anna.Lee")).thenReturn(Optional.of(existing));

        Trainer changes = trainer(null, "Ann", "Leigh");
        changes.getUser().setPassword("newPass");
        changes.setSpecialization(new TrainingType("Pilates"));
        TrainingType managedPilates = new TrainingType("Pilates");
        when(trainingTypeDao.findByName("Pilates")).thenReturn(Optional.of(managedPilates));

        Trainer result = service.update("Anna.Lee", changes);

        assertSame(existing, result);
        assertEquals("Anna.Lee", result.getUser().getUsername());
        assertEquals("oldPass123", result.getUser().getPassword());
        assertEquals("Ann", result.getUser().getFirstName());
        assertEquals("Leigh", result.getUser().getLastName());
        assertSame(managedPilates, result.getSpecialization());
        verify(dao, never()).create(any());
    }

    @Test
    void should_throwEntityNotFound_when_updateWithMissingUsername() {
        Trainer changes = trainer(null, "Anna", "Lee");
        changes.setSpecialization(new TrainingType("Yoga"));
        when(trainingTypeDao.findByName("Yoga")).thenReturn(Optional.of(new TrainingType("Yoga")));
        when(dao.findByUsername("Ghost.User")).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.update("Ghost.User", changes));
    }

    @Test
    void should_throwIllegalArgument_when_updateWithNullUser() {
        assertThrows(IllegalArgumentException.class, () -> service.update("Anna.Lee", new Trainer()));
        verifyNoInteractions(dao);
    }

    @Test
    void should_throwIllegalArgument_when_updateWithNull() {
        assertThrows(IllegalArgumentException.class, () -> service.update("Anna.Lee", null));
        verifyNoInteractions(dao);
    }

    @Test
    void should_leaveStoredTrainerUnchanged_when_updateHasValidFirstNameAndBlankLastName() {
        Trainer stored = trainer("Anna.Lee", "Anna", "Lee");
        TrainingType yoga = new TrainingType("Yoga");
        stored.setSpecialization(yoga);
        // lenient: the lookup may or may not happen before validation; the stored object must stay intact either way
        lenient().when(dao.findByUsername("Anna.Lee")).thenReturn(Optional.of(stored));
        Trainer changes = trainer(null, "Ann", " ");
        changes.setSpecialization(new TrainingType("Pilates"));

        assertThrows(IllegalArgumentException.class, () -> service.update("Anna.Lee", changes));

        assertEquals("Anna", stored.getUser().getFirstName());
        assertEquals("Lee", stored.getUser().getLastName());
        assertSame(yoga, stored.getSpecialization());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void should_throwIllegalArgument_when_selectByUsernameWithBlank(String username) {
        assertThrows(IllegalArgumentException.class, () -> service.selectByUsername(username));
        verifyNoInteractions(dao);
    }

    @Test
    void should_returnTrainer_when_selectByUsernameOfExisting() {
        Trainer existing = trainer("Anna.Lee", "Anna", "Lee");
        when(dao.findByUsername("Anna.Lee")).thenReturn(Optional.of(existing));

        assertSame(existing, service.selectByUsername("Anna.Lee"));
    }

    @Test
    void should_throwEntityNotFound_when_selectByUsernameOfMissing() {
        when(dao.findByUsername("Anna.Lee")).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.selectByUsername("Anna.Lee"));
    }

    @Test
    void should_delegateToDao_when_findNotAssignedToTrainee() {
        List<Trainer> unassigned = List.of(trainer("Anna.Lee", "Anna", "Lee"));
        when(dao.findNotAssignedToTrainee("John.Smith")).thenReturn(unassigned);

        assertSame(unassigned, service.findNotAssignedToTrainee("John.Smith"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void should_throwIllegalArgument_when_findNotAssignedToTraineeWithBlankUsername(String username) {
        assertThrows(IllegalArgumentException.class, () -> service.findNotAssignedToTrainee(username));
        verifyNoInteractions(dao);
    }

    private static Trainer trainer(String username, String firstName, String lastName) {
        User user = new User();
        user.setUsername(username);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        Trainer trainer = new Trainer();
        trainer.setUser(user);
        return trainer;
    }
}
