package com.durmishd.gymcrm.service;

import com.durmishd.gymcrm.dao.UserDao;
import com.durmishd.gymcrm.exceptions.EntityNotFoundException;
import com.durmishd.gymcrm.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    private static final String CURRENT_PASSWORD = "Pa55w0rd!x";

    @Mock
    private UserDao userDao;

    private UserServiceImpl service;
    private User user;

    @BeforeEach
    void setUp() {
        service = new UserServiceImpl();
        service.setUserDao(userDao);
        user = new User();
        user.setUsername("John.Smith");
        user.setPassword(CURRENT_PASSWORD);
    }

    @Test
    void should_setNewPassword_when_changePasswordWithValidPassword() {
        when(userDao.findByUsername("John.Smith")).thenReturn(Optional.of(user));

        service.changePassword("John.Smith", "N3wPassw0rd!");

        assertEquals("N3wPassw0rd!", user.getPassword());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"          "})
    void should_throwIllegalArgument_when_changePasswordWithBlankPassword(String newPassword) {
        assertThrows(IllegalArgumentException.class, () -> service.changePassword("John.Smith", newPassword));

        verifyNoInteractions(userDao);
        assertEquals(CURRENT_PASSWORD, user.getPassword());
    }

    @Test
    void should_throwIllegalArgument_when_changePasswordWithShortPassword() {
        assertThrows(IllegalArgumentException.class, () -> service.changePassword("John.Smith", "Sh0rt!pw9"));

        verifyNoInteractions(userDao);
        assertEquals(CURRENT_PASSWORD, user.getPassword());
    }

    @Test
    void should_throwIllegalArgument_when_changePasswordWithTooLongPassword() {
        String tooLong = "a".repeat(UserServiceImpl.MAX_PASSWORD_LENGTH + 1);

        assertThrows(IllegalArgumentException.class, () -> service.changePassword("John.Smith", tooLong));

        verifyNoInteractions(userDao);
        assertEquals(CURRENT_PASSWORD, user.getPassword());
    }

    @Test
    void should_throwIllegalArgument_when_changePasswordToCurrentPassword() {
        when(userDao.findByUsername("John.Smith")).thenReturn(Optional.of(user));

        assertThrows(IllegalArgumentException.class, () -> service.changePassword("John.Smith", CURRENT_PASSWORD));

        assertEquals(CURRENT_PASSWORD, user.getPassword());
    }

    @Test
    void should_throwEntityNotFound_when_changePasswordOfUnknownUser() {
        when(userDao.findByUsername("Ghost.User")).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.changePassword("Ghost.User", "N3wPassw0rd!"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void should_throwIllegalArgument_when_changePasswordWithBlankUsername(String username) {
        assertThrows(IllegalArgumentException.class, () -> service.changePassword(username, "N3wPassw0rd!"));
        verifyNoInteractions(userDao);
    }

    @Test
    void should_activate_when_setActiveTrueOnInactiveUser() {
        user.setActive(false);
        when(userDao.findByUsername("John.Smith")).thenReturn(Optional.of(user));

        service.setActive("John.Smith", true);

        assertTrue(user.isActive());
    }

    @Test
    void should_deactivate_when_setActiveFalseOnActiveUser() {
        user.setActive(true);
        when(userDao.findByUsername("John.Smith")).thenReturn(Optional.of(user));

        service.setActive("John.Smith", false);

        assertFalse(user.isActive());
    }

    @Test
    void should_throwIllegalState_when_activatingActiveUser() {
        user.setActive(true);
        when(userDao.findByUsername("John.Smith")).thenReturn(Optional.of(user));

        IllegalStateException e = assertThrows(IllegalStateException.class, () -> service.setActive("John.Smith", true));

        assertEquals("User John.Smith is already active", e.getMessage());
        assertTrue(user.isActive());
    }

    @Test
    void should_throwIllegalState_when_deactivatingInactiveUser() {
        user.setActive(false);
        when(userDao.findByUsername("John.Smith")).thenReturn(Optional.of(user));

        IllegalStateException e = assertThrows(IllegalStateException.class, () -> service.setActive("John.Smith", false));

        assertEquals("User John.Smith is already inactive", e.getMessage());
        assertFalse(user.isActive());
    }

    @Test
    void should_throwEntityNotFound_when_setActiveOnUnknownUser() {
        when(userDao.findByUsername("Ghost.User")).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.setActive("Ghost.User", true));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void should_throwIllegalArgument_when_setActiveWithBlankUsername(String username) {
        assertThrows(IllegalArgumentException.class, () -> service.setActive(username, true));
        verifyNoInteractions(userDao);
    }
}
