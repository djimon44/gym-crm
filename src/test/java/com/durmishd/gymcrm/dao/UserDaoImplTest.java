package com.durmishd.gymcrm.dao;

import com.durmishd.gymcrm.config.AppConfig;
import com.durmishd.gymcrm.model.Trainee;
import com.durmishd.gymcrm.model.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringJUnitConfig(AppConfig.class)
@Transactional
class UserDaoImplTest {

    @Autowired
    private UserDao userDao;
    @PersistenceContext
    private EntityManager em;

    private String username;

    @BeforeEach
    void setUp() {
        Trainee trainee = new TestData(em).trainee("John");
        username = trainee.getUser().getUsername();
        em.flush();
        em.clear();
    }

    @Test
    void should_returnTrue_when_existsByUsernameOfExistingUser() {
        assertTrue(userDao.existsByUsername(username));
    }

    @Test
    void should_returnFalse_when_existsByUsernameOfUnknownUser() {
        assertFalse(userDao.existsByUsername("Ghost.User"));
    }

    @Test
    void should_returnUser_when_findByUsernameOfExistingUser() {
        Optional<User> result = userDao.findByUsername(username);

        assertTrue(result.isPresent());
        assertEquals(username, result.get().getUsername());
        assertEquals("John", result.get().getFirstName());
    }

    @Test
    void should_returnEmpty_when_findByUsernameOfUnknownUser() {
        assertTrue(userDao.findByUsername("Ghost.User").isEmpty());
    }
}
