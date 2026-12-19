package com.durmishd.gymcrm.dao;

import com.durmishd.gymcrm.config.AppConfig;
import com.durmishd.gymcrm.model.Trainee;
import com.durmishd.gymcrm.model.Trainer;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringJUnitConfig(AppConfig.class)
@Transactional
class TrainerDaoImplTest {

    @Autowired
    private TrainerDao trainerDao;
    @PersistenceContext
    private EntityManager em;

    private TestData data;

    @BeforeEach
    void setUp() {
        data = new TestData(em);
    }

    @Test
    void should_returnTrainerWithUser_when_findByUsernameOfExisting() {
        String username = data.trainer("Anna", "Yoga").getUser().getUsername();
        em.flush();
        em.clear();

        Optional<Trainer> result = trainerDao.findByUsername(username);

        assertTrue(result.isPresent());
        assertEquals(username, result.get().getUser().getUsername());
    }

    @Test
    void should_returnEmpty_when_findByUsernameOfUnknown() {
        assertTrue(trainerDao.findByUsername("Ghost.User").isEmpty());
    }

    @Test
    void should_returnOnlyMatchingTrainers_when_findByUsernames() {
        String anna = username(data.trainer("Anna", "Yoga"));
        String mark = username(data.trainer("Mark", "Fitness"));
        data.trainer("Nino", "Zumba");
        em.flush();
        em.clear();

        List<Trainer> result = trainerDao.findByUsernames(List.of(anna, mark, "Ghost.User"));

        assertEquals(Set.of(anna, mark), usernames(result));
    }

    @Test
    void should_returnUnassignedActiveTrainersOnly_when_findNotAssignedToTrainee() {
        Trainee trainee = data.trainee("John");
        Trainer assigned = data.trainer("Anna", "Yoga");
        Trainer unassigned = data.trainer("Mark", "Fitness");
        Trainer inactive = data.trainer("Nino", "Zumba", false);
        trainee.addTrainer(assigned);
        em.flush();
        em.clear();

        List<Trainer> result = trainerDao.findNotAssignedToTrainee(trainee.getUser().getUsername());

        Set<String> usernames = usernames(result);
        assertEquals(Set.of(username(unassigned)), usernames);
        assertFalse(usernames.contains(username(assigned)));
        assertFalse(usernames.contains(username(inactive)));
    }

    @Test
    void should_returnAllActiveTrainers_when_findNotAssignedToTraineeWithoutTrainers() {
        Trainee trainee = data.trainee("John");
        Trainer anna = data.trainer("Anna", "Yoga");
        Trainer mark = data.trainer("Mark", "Fitness");
        data.trainer("Nino", "Zumba", false);
        em.flush();
        em.clear();

        List<Trainer> result = trainerDao.findNotAssignedToTrainee(trainee.getUser().getUsername());

        assertEquals(Set.of(username(anna), username(mark)), usernames(result));
    }

    private static String username(Trainer trainer) {
        return trainer.getUser().getUsername();
    }

    private static Set<String> usernames(Collection<Trainer> trainers) {
        return trainers.stream().map(TrainerDaoImplTest::username).collect(Collectors.toSet());
    }
}
