package com.durmishd.gymcrm.service;

import com.durmishd.gymcrm.dao.TraineeDao;
import com.durmishd.gymcrm.exceptions.EntityNotFoundException;
import com.durmishd.gymcrm.model.Trainee;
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

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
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
        assertEquals("John.Smith2", result.getUsername());
        assertEquals("Pa55w0rd!x", result.getPassword());
        assertTrue(result.isActive());
        verify(dao).create(trainee);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void should_throwIllegalArgument_when_createWithBlankFirstName(String firstName) {
        Trainee trainee = trainee(null, firstName, "Smith");

        assertThrows(IllegalArgumentException.class, () -> service.create(trainee));
        verify(dao, never()).create(any());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void should_throwIllegalArgument_when_createWithBlankLastName(String lastName) {
        Trainee trainee = trainee(null, "John", lastName);

        assertThrows(IllegalArgumentException.class, () -> service.create(trainee));
        verify(dao, never()).create(any());
    }

    @Test
    void should_keepUsernameAndPassword_when_update() {
        Trainee existing = trainee(1L, "John", "Smith");
        existing.setUsername("John.Smith");
        existing.setPassword("oldPass123");
        existing.setActive(true);
        when(dao.findById(1L)).thenReturn(Optional.of(existing));

        Trainee changes = trainee(1L, "Johnny", "Smithson");
        changes.setUsername("hacker");
        changes.setPassword("newPass");
        changes.setAddress("Batumi");
        changes.setDateOfBirth(LocalDate.of(2000, 1, 15));

        Trainee result = service.update(changes);

        assertEquals("John.Smith", result.getUsername());
        assertEquals("oldPass123", result.getPassword());
        assertEquals("Johnny", result.getFirstName());
        assertEquals("Smithson", result.getLastName());
        assertEquals("Batumi", result.getAddress());
        assertEquals(LocalDate.of(2000, 1, 15), result.getDateOfBirth());
        assertTrue(result.isActive());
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
    void should_throwIllegalArgument_when_updateWithBlankName() {
        when(dao.findById(1L)).thenReturn(Optional.of(trainee(1L, "John", "Smith")));

        assertThrows(IllegalArgumentException.class, () -> service.update(trainee(1L, " ", "Smith")));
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
        Trainee trainee = new Trainee();
        trainee.setUserId(id);
        trainee.setFirstName(firstName);
        trainee.setLastName(lastName);
        return trainee;
    }
}
