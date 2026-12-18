package com.durmishd.gymcrm.service;

import com.durmishd.gymcrm.dao.TraineeDao;
import com.durmishd.gymcrm.exceptions.EntityNotFoundException;
import com.durmishd.gymcrm.model.Trainee;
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

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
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
class TraineeServiceImplTest {

    @Mock
    private TraineeDao dao;
    @Mock
    private PasswordGenerator passwordGenerator;
    @Mock
    private UsernameGenerator usernameGenerator;

    private TraineeServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new TraineeServiceImpl();
        service.setTraineeDao(dao);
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
        Trainee existing = trainee(1L, "John", "Smith");
        existing.getUser().setUsername("John.Smith");
        existing.getUser().setPassword("oldPass123");
        existing.getUser().setActive(true);
        when(dao.findById(1L)).thenReturn(Optional.of(existing));

        Trainee changes = trainee(1L, "Johnny", "Smithson");
        changes.getUser().setUsername("hacker");
        changes.getUser().setPassword("newPass");
        changes.setAddress("Batumi");
        changes.setDateOfBirth(LocalDate.of(2000, 1, 15));

        Trainee result = service.update(changes);

        assertEquals("John.Smith", result.getUser().getUsername());
        assertEquals("oldPass123", result.getUser().getPassword());
        assertEquals("Johnny", result.getUser().getFirstName());
        assertEquals("Smithson", result.getUser().getLastName());
        assertEquals("Batumi", result.getAddress());
        assertEquals(LocalDate.of(2000, 1, 15), result.getDateOfBirth());
        assertTrue(result.getUser().isActive());
        verify(dao).update(existing);
    }

    @Test
    void should_throwEntityNotFound_when_updateWithMissingId() {
        when(dao.findById(7L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.update(trainee(7L, "John", "Smith")));
        verify(dao, never()).update(any());
    }

    @Test
    void should_throwIllegalArgument_when_updateWithNullId() {
        assertThrows(IllegalArgumentException.class, () -> service.update(trainee(null, "John", "Smith")));
        verify(dao, never()).update(any());
    }

    @Test
    void should_throwIllegalArgument_when_updateWithNull() {
        assertThrows(IllegalArgumentException.class, () -> service.update(null));
        verifyNoInteractions(dao);
    }

    @Test
    void should_leaveStoredTraineeUnchanged_when_updateHasValidFirstNameAndBlankLastName() {
        Trainee stored = trainee(1L, "John", "Smith");
        stored.setAddress("Tbilisi");
        // lenient: the lookup may or may not happen before validation; the stored object must stay intact either way
        lenient().when(dao.findById(1L)).thenReturn(Optional.of(stored));
        Trainee changes = trainee(1L, "Johnny", " ");
        changes.setAddress("Batumi");

        assertThrows(IllegalArgumentException.class, () -> service.update(changes));

        assertEquals("John", stored.getUser().getFirstName());
        assertEquals("Smith", stored.getUser().getLastName());
        assertEquals("Tbilisi", stored.getAddress());
        verify(dao, never()).update(any());
    }

    @Test
    void should_returnTrainee_when_selectByIdOfExisting() {
        Trainee existing = trainee(1L, "John", "Smith");
        when(dao.findById(1L)).thenReturn(Optional.of(existing));

        assertSame(existing, service.selectById(1L));
    }

    @Test
    void should_throwEntityNotFound_when_selectByIdOfMissing() {
        when(dao.findById(1L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.selectById(1L));
    }

    @Test
    void should_throwIllegalArgument_when_selectByIdWithNull() {
        assertThrows(IllegalArgumentException.class, () -> service.selectById(null));
        verifyNoInteractions(dao);
    }

    @Test
    void should_throwIllegalArgument_when_deleteWithNull() {
        assertThrows(IllegalArgumentException.class, () -> service.delete(null));
        verifyNoInteractions(dao);
    }

    @Test
    void should_delegateToDao_when_selectAll() {
        List<Trainee> all = List.of(trainee(1L, "John", "Smith"));
        when(dao.findAll()).thenReturn(all);

        assertSame(all, service.selectAll());
    }

    @Test
    void should_deleteWithoutError_when_deleteExisting() {
        when(dao.delete(1L)).thenReturn(Optional.of(trainee(1L, "John", "Smith")));

        assertDoesNotThrow(() -> service.delete(1L));
        verify(dao).delete(1L);
    }

    @Test
    void should_throwEntityNotFound_when_deleteMissing() {
        when(dao.delete(1L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.delete(1L));
    }

    private static Trainee trainee(Long id, String firstName, String lastName) {
        User user = new User();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        Trainee trainee = new Trainee();
        trainee.setUser(user);
        ReflectionTestUtils.setField(trainee, "id", id);
        return trainee;
    }
}
