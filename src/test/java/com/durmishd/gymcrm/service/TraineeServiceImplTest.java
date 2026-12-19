package com.durmishd.gymcrm.service;

import com.durmishd.gymcrm.dao.TraineeDao;
import com.durmishd.gymcrm.dao.TrainerDao;
import com.durmishd.gymcrm.exceptions.EntityNotFoundException;
import com.durmishd.gymcrm.model.Trainee;
import com.durmishd.gymcrm.model.Trainer;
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

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
class TraineeServiceImplTest {

    @Mock
    private TraineeDao dao;
    @Mock
    private TrainerDao trainerDao;
    @Mock
    private PasswordGenerator passwordGenerator;
    @Mock
    private UsernameGenerator usernameGenerator;

    private TraineeServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new TraineeServiceImpl();
        service.setTraineeDao(dao);
        service.setTrainerDao(trainerDao);
        service.setPasswordGenerator(passwordGenerator);
        service.setUsernameGenerator(usernameGenerator);
    }

    @Test
    void should_setGeneratedCredentialsAndActivate_when_create() {
        Trainee trainee = trainee(null, "John", "Smith");
        when(passwordGenerator.generatePassword()).thenReturn("Pa55w0rd!x");
        when(usernameGenerator.generateUsername("John", "Smith")).thenReturn("John.Smith2");
        when(dao.create(trainee)).thenReturn(trainee);

        Trainee result = service.create(trainee);

        assertSame(trainee, result);
        assertEquals("John.Smith2", result.getUser().getUsername());
        assertEquals("Pa55w0rd!x", result.getUser().getPassword());
        assertTrue(result.getUser().isActive());
        verify(dao).create(trainee);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void should_throwIllegalArgument_when_createWithBlankFirstName(String firstName) {
        Trainee trainee = trainee(null, firstName, "Smith");

        assertThrows(IllegalArgumentException.class, () -> service.create(trainee));
        verify(dao, never()).create(any());
        verifyNoInteractions(passwordGenerator, usernameGenerator);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void should_throwIllegalArgument_when_createWithBlankLastName(String lastName) {
        Trainee trainee = trainee(null, "John", lastName);

        assertThrows(IllegalArgumentException.class, () -> service.create(trainee));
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
        Trainee existing = trainee("John.Smith", "John", "Smith");
        existing.getUser().setPassword("oldPass123");
        existing.getUser().setActive(true);
        when(dao.findByUsername("John.Smith")).thenReturn(Optional.of(existing));

        Trainee changes = trainee(null, "Johnny", "Smithson");
        changes.getUser().setPassword("newPass");
        changes.setAddress("Batumi");
        changes.setDateOfBirth(LocalDate.of(2000, 1, 15));

        Trainee result = service.update("John.Smith", changes);

        assertSame(existing, result);
        assertEquals("John.Smith", result.getUser().getUsername());
        assertEquals("oldPass123", result.getUser().getPassword());
        assertEquals("Johnny", result.getUser().getFirstName());
        assertEquals("Smithson", result.getUser().getLastName());
        assertEquals("Batumi", result.getAddress());
        assertEquals(LocalDate.of(2000, 1, 15), result.getDateOfBirth());
        assertTrue(result.getUser().isActive());
        verify(dao, never()).create(any());
    }

    @Test
    void should_throwEntityNotFound_when_updateWithMissingUsername() {
        when(dao.findByUsername("Ghost.User")).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.update("Ghost.User", trainee(null, "John", "Smith")));
    }

    @Test
    void should_throwIllegalArgument_when_updateWithNullUser() {
        assertThrows(IllegalArgumentException.class, () -> service.update("John.Smith", new Trainee()));
        verifyNoInteractions(dao);
    }

    @Test
    void should_throwIllegalArgument_when_updateWithNull() {
        assertThrows(IllegalArgumentException.class, () -> service.update("John.Smith", null));
        verifyNoInteractions(dao);
    }

    @Test
    void should_leaveStoredTraineeUnchanged_when_updateHasValidFirstNameAndBlankLastName() {
        Trainee stored = trainee("John.Smith", "John", "Smith");
        stored.setAddress("Tbilisi");
        // lenient: the lookup may or may not happen before validation; the stored object must stay intact either way
        lenient().when(dao.findByUsername("John.Smith")).thenReturn(Optional.of(stored));
        Trainee changes = trainee(null, "Johnny", " ");
        changes.setAddress("Batumi");

        assertThrows(IllegalArgumentException.class, () -> service.update("John.Smith", changes));

        assertEquals("John", stored.getUser().getFirstName());
        assertEquals("Smith", stored.getUser().getLastName());
        assertEquals("Tbilisi", stored.getAddress());
    }

    @Test
    void should_returnTrainee_when_selectByUsernameOfExisting() {
        Trainee existing = trainee("John.Smith", "John", "Smith");
        when(dao.findByUsername("John.Smith")).thenReturn(Optional.of(existing));

        assertSame(existing, service.selectByUsername("John.Smith"));
    }

    @Test
    void should_throwEntityNotFound_when_selectByUsernameOfMissing() {
        when(dao.findByUsername("John.Smith")).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.selectByUsername("John.Smith"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void should_throwIllegalArgument_when_selectByUsernameWithBlank(String username) {
        assertThrows(IllegalArgumentException.class, () -> service.selectByUsername(username));
        verifyNoInteractions(dao);
    }

    @Test
    void should_throwIllegalArgument_when_deleteWithNull() {
        assertThrows(IllegalArgumentException.class, () -> service.delete(null));
        verifyNoInteractions(dao);
    }

    @Test
    void should_deleteLoadedTrainee_when_deleteExisting() {
        Trainee existing = trainee("John.Smith", "John", "Smith");
        when(dao.findByUsername("John.Smith")).thenReturn(Optional.of(existing));

        service.delete("John.Smith");

        verify(dao).delete(existing);
    }

    @Test
    void should_throwEntityNotFound_when_deleteMissing() {
        when(dao.findByUsername("John.Smith")).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.delete("John.Smith"));
        verify(dao, never()).delete(any());
    }

    @Test
    void should_replaceTrainersAndSyncBothSides_when_updateTrainers() {
        Trainee trainee = trainee("John.Smith", "John", "Smith");
        Trainer old = trainer("Old.Coach");
        trainee.addTrainer(old);
        Trainer anna = trainer("Anna.Lee");
        Trainer mark = trainer("Mark.Ray");
        when(dao.findByUsername("John.Smith")).thenReturn(Optional.of(trainee));
        when(trainerDao.findByUsernames(List.of("Anna.Lee", "Mark.Ray"))).thenReturn(List.of(anna, mark));

        Set<Trainer> result = service.updateTrainers("John.Smith", List.of("Anna.Lee", "Mark.Ray", "Anna.Lee"));

        assertEquals(Set.of(anna, mark), result);
        assertTrue(anna.getTrainees().contains(trainee));
        assertTrue(mark.getTrainees().contains(trainee));
        assertFalse(old.getTrainees().contains(trainee));
    }

    @Test
    void should_throwEntityNotFoundAndKeepTrainers_when_updateTrainersWithUnknownUsername() {
        Trainee trainee = trainee("John.Smith", "John", "Smith");
        Trainer old = trainer("Old.Coach");
        trainee.addTrainer(old);
        when(dao.findByUsername("John.Smith")).thenReturn(Optional.of(trainee));
        when(trainerDao.findByUsernames(List.of("Anna.Lee", "Ghost.User"))).thenReturn(List.of(trainer("Anna.Lee")));

        EntityNotFoundException e = assertThrows(EntityNotFoundException.class,
                () -> service.updateTrainers("John.Smith", List.of("Anna.Lee", "Ghost.User")));

        assertTrue(e.getMessage().contains("Ghost.User"));
        assertEquals(Set.of(old), trainee.getTrainers());
        assertTrue(old.getTrainees().contains(trainee));
    }

    @Test
    void should_removeAllTrainers_when_updateTrainersWithEmptyList() {
        Trainee trainee = trainee("John.Smith", "John", "Smith");
        Trainer old = trainer("Old.Coach");
        trainee.addTrainer(old);
        when(dao.findByUsername("John.Smith")).thenReturn(Optional.of(trainee));

        Set<Trainer> result = service.updateTrainers("John.Smith", List.of());

        assertTrue(result.isEmpty());
        assertFalse(old.getTrainees().contains(trainee));
        verifyNoInteractions(trainerDao);
    }

    @Test
    void should_throwIllegalArgument_when_updateTrainersWithNullList() {
        assertThrows(IllegalArgumentException.class, () -> service.updateTrainers("John.Smith", null));
        verifyNoInteractions(dao, trainerDao);
    }

    private static Trainer trainer(String username) {
        User user = new User();
        user.setUsername(username);
        Trainer trainer = new Trainer();
        trainer.setUser(user);
        return trainer;
    }

    private static Trainee trainee(String username, String firstName, String lastName) {
        User user = new User();
        user.setUsername(username);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        Trainee trainee = new Trainee();
        trainee.setUser(user);
        return trainee;
    }
}
