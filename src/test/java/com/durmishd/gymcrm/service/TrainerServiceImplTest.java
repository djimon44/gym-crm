package com.durmishd.gymcrm.service;

import com.durmishd.gymcrm.dao.TrainerDao;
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
import org.springframework.test.util.ReflectionTestUtils;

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
    private PasswordGenerator passwordGenerator;
    @Mock
    private UsernameGenerator usernameGenerator;

    private TrainerServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new TrainerServiceImpl();
        service.setTrainerDao(dao);
        service.setPasswordGenerator(passwordGenerator);
        service.setUsernameGenerator(usernameGenerator);
    }

    @Test
    void should_setGeneratedCredentialsAndActivate_when_create() {
        Trainer trainer = trainer(null, "Anna", "Lee");
        when(passwordGenerator.generatePassword()).thenReturn("Pa55w0rd!x");
        when(usernameGenerator.generateUsername("Anna", "Lee")).thenReturn("Anna.Lee1");
        when(dao.create(trainer)).thenReturn(trainer);

        Trainer result = service.create(trainer);

        assertSame(trainer, result);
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
        Trainer existing = trainer(1L, "Anna", "Lee");
        existing.getUser().setUsername("Anna.Lee");
        existing.getUser().setPassword("oldPass123");
        existing.setSpecialization(new TrainingType("Yoga"));
        when(dao.findById(1L)).thenReturn(Optional.of(existing));

        Trainer changes = trainer(1L, "Ann", "Leigh");
        changes.getUser().setUsername("hacker");
        changes.getUser().setPassword("newPass");
        TrainingType pilates = new TrainingType("Pilates");
        changes.setSpecialization(pilates);

        Trainer result = service.update(changes);

        assertEquals("Anna.Lee", result.getUser().getUsername());
        assertEquals("oldPass123", result.getUser().getPassword());
        assertEquals("Ann", result.getUser().getFirstName());
        assertEquals("Leigh", result.getUser().getLastName());
        assertSame(pilates, result.getSpecialization());
        verify(dao).update(existing);
    }

    @Test
    void should_throwEntityNotFound_when_updateWithMissingId() {
        when(dao.findById(7L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.update(trainer(7L, "Anna", "Lee")));
        verify(dao, never()).update(any());
    }

    @Test
    void should_throwIllegalArgument_when_updateWithNullId() {
        assertThrows(IllegalArgumentException.class, () -> service.update(trainer(null, "Anna", "Lee")));
        verify(dao, never()).update(any());
    }

    @Test
    void should_throwIllegalArgument_when_updateWithNull() {
        assertThrows(IllegalArgumentException.class, () -> service.update(null));
        verifyNoInteractions(dao);
    }

    @Test
    void should_leaveStoredTrainerUnchanged_when_updateHasValidFirstNameAndBlankLastName() {
        Trainer stored = trainer(1L, "Anna", "Lee");
        TrainingType yoga = new TrainingType("Yoga");
        stored.setSpecialization(yoga);
        // lenient: the lookup may or may not happen before validation; the stored object must stay intact either way
        lenient().when(dao.findById(1L)).thenReturn(Optional.of(stored));
        Trainer changes = trainer(1L, "Ann", " ");
        changes.setSpecialization(new TrainingType("Pilates"));

        assertThrows(IllegalArgumentException.class, () -> service.update(changes));

        assertEquals("Anna", stored.getUser().getFirstName());
        assertEquals("Lee", stored.getUser().getLastName());
        assertSame(yoga, stored.getSpecialization());
        verify(dao, never()).update(any());
    }

    @Test
    void should_throwIllegalArgument_when_selectByIdWithNull() {
        assertThrows(IllegalArgumentException.class, () -> service.selectById(null));
        verifyNoInteractions(dao);
    }

    @Test
    void should_returnTrainer_when_selectByIdOfExisting() {
        Trainer existing = trainer(1L, "Anna", "Lee");
        when(dao.findById(1L)).thenReturn(Optional.of(existing));

        assertSame(existing, service.selectById(1L));
    }

    @Test
    void should_throwEntityNotFound_when_selectByIdOfMissing() {
        when(dao.findById(1L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.selectById(1L));
    }

    @Test
    void should_delegateToDao_when_selectAll() {
        List<Trainer> all = List.of(trainer(1L, "Anna", "Lee"));
        when(dao.findAll()).thenReturn(all);

        assertSame(all, service.selectAll());
    }

    private static Trainer trainer(Long id, String firstName, String lastName) {
        User user = new User();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        Trainer trainer = new Trainer();
        trainer.setUser(user);
        ReflectionTestUtils.setField(trainer, "id", id);
        return trainer;
    }
}
