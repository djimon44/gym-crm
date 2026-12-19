package com.durmishd.gymcrm.dao;

import com.durmishd.gymcrm.config.AppConfig;
import com.durmishd.gymcrm.model.Trainee;
import com.durmishd.gymcrm.model.Trainer;
import com.durmishd.gymcrm.model.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringJUnitConfig(AppConfig.class)
@Transactional
class TraineeDaoImplTest {

    @Autowired
    private TraineeDao traineeDao;
    @PersistenceContext
    private EntityManager em;

    private TestData data;

    @BeforeEach
    void setUp() {
        data = new TestData(em);
    }

    @Test
    void should_assignIdsToTraineeAndUser_when_create() {
        User user = new User();
        user.setFirstName("John");
        user.setLastName("Smith");
        user.setUsername("John.Smith.create");
        user.setPassword(TestData.PASSWORD);
        user.setActive(true);
        Trainee trainee = new Trainee();
        trainee.setUser(user);

        Trainee result = traineeDao.create(trainee);
        em.flush();

        assertNotNull(result.getId());
        assertNotNull(result.getUser().getId());
    }

    @Test
    void should_returnTraineeWithUser_when_findByUsernameOfExisting() {
        String username = data.trainee("John").getUser().getUsername();
        em.flush();
        em.clear();

        Optional<Trainee> result = traineeDao.findByUsername(username);

        assertTrue(result.isPresent());
        assertTrue(em.getEntityManagerFactory().getPersistenceUnitUtil().isLoaded(result.get(), "user"));
        assertEquals(username, result.get().getUser().getUsername());
        assertEquals("Tbilisi", result.get().getAddress());
    }

    @Test
    void should_returnEmpty_when_findByUsernameOfUnknown() {
        assertTrue(traineeDao.findByUsername("Ghost.User").isEmpty());
    }

    @Test
    void should_deleteTraineeUserTrainingsAndLinksButKeepTrainer_when_delete() {
        Trainee trainee = data.trainee("John");
        Trainer trainer = data.trainer("Anna", "Yoga");
        trainee.addTrainer(trainer);
        data.training(trainee, trainer, "Yoga", LocalDate.of(2026, 3, 1), "Morning Yoga");
        data.training(trainee, trainer, "Stretching", LocalDate.of(2026, 3, 8), "Evening Stretch");
        em.flush();
        Long traineeId = trainee.getId();
        Long traineeUserId = trainee.getUser().getId();
        Long trainerId = trainer.getId();
        Long trainerUserId = trainer.getUser().getId();
        String username = trainee.getUser().getUsername();
        em.clear();
        assertEquals(2L, countTrainingsOf(traineeId));
        assertEquals(1L, countLinksOf(traineeId));

        // Same path as TraineeServiceImpl.delete: load by username, then delete
        traineeDao.delete(traineeDao.findByUsername(username).orElseThrow());
        em.flush();
        em.clear();

        assertEquals(0L, countTrainingsOf(traineeId));
        assertEquals(0L, em.createQuery("select count(t) from Trainee t where t.id = :id", Long.class)
                .setParameter("id", traineeId).getSingleResult());
        assertEquals(0L, countUsers(traineeUserId));
        assertEquals(0L, countLinksOf(traineeId));
        assertEquals(1L, em.createQuery("select count(t) from Trainer t where t.id = :id", Long.class)
                .setParameter("id", trainerId).getSingleResult());
        assertEquals(1L, countUsers(trainerUserId));
    }

    private long countTrainingsOf(Long traineeId) {
        return em.createQuery("select count(t) from Training t where t.trainee.id = :id", Long.class)
                .setParameter("id", traineeId)
                .getSingleResult();
    }

    private long countUsers(Long userId) {
        return em.createQuery("select count(u) from User u where u.id = :id", Long.class)
                .setParameter("id", userId)
                .getSingleResult();
    }

    private long countLinksOf(Long traineeId) {
        return ((Number) em.createNativeQuery("select count(*) from trainee_trainer where trainee_id = ?1")
                .setParameter(1, traineeId)
                .getSingleResult()).longValue();
    }
}
