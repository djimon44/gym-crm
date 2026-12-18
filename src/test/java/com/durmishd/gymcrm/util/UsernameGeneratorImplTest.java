package com.durmishd.gymcrm.util;

import com.durmishd.gymcrm.dao.UserDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsernameGeneratorImplTest {

    @Mock
    private UserDao userDao;

    private UsernameGeneratorImpl generator;

    @BeforeEach
    void setUp() {
        generator = new UsernameGeneratorImpl();
        generator.setUserDao(userDao);
    }

    @Test
    void should_returnBase_when_baseIsFree() {
        Set<String> taken = Set.of("Anna.Lee");

        assertEquals("John.Smith", UsernameGeneratorImpl.generateUnique("John.Smith", u -> taken.contains(u)));
    }

    @Test
    void should_returnBase_when_nothingIsTaken() {
        assertEquals("John.Smith", UsernameGeneratorImpl.generateUnique("John.Smith", u -> false));
    }

    @Test
    void should_appendSuffix1_when_onlyBaseIsTaken() {
        assertEquals("John.Smith1", UsernameGeneratorImpl.generateUnique("John.Smith", u -> u.equals("John.Smith")));
    }

    @Test
    void should_appendNextFreeSuffix_when_baseAndSuffix1AreTaken() {
        Set<String> taken = Set.of("John.Smith", "John.Smith1");

        String result = UsernameGeneratorImpl.generateUnique("John.Smith", u -> taken.contains(u));

        assertEquals("John.Smith2", result);
    }

    @Test
    void should_returnFirstName_dot_lastName_when_usernameIsFree() {
        when(userDao.existsByUsername("John.Smith")).thenReturn(false);

        assertEquals("John.Smith", generator.generateUsername("John", "Smith"));
    }

    @Test
    void should_appendNextFreeSuffix_when_userDaoReportsBaseAndSuffix1Taken() {
        when(userDao.existsByUsername("John.Smith")).thenReturn(true);
        when(userDao.existsByUsername("John.Smith1")).thenReturn(true);
        when(userDao.existsByUsername("John.Smith2")).thenReturn(false);

        assertEquals("John.Smith2", generator.generateUsername("John", "Smith"));
    }
}
