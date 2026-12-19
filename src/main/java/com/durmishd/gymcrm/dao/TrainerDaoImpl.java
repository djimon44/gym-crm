package com.durmishd.gymcrm.dao;

import com.durmishd.gymcrm.model.Trainer;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class TrainerDaoImpl implements TrainerDao {
    private static final Logger log = LoggerFactory.getLogger(TrainerDaoImpl.class);

    @PersistenceContext
    private EntityManager em;

    @Override
    public Trainer create(Trainer trainer) {
        em.persist(trainer);
        log.debug("Trainer created: {}", trainer.getUser().getUsername());
        return trainer;
    }

    @Override
    public Optional<Trainer> findByUsername(String username) {
        log.debug("Finding trainer by username: {}", username);
        return em.createQuery(
                        "select t from Trainer t join fetch t.user u where u.username = :username",
                        Trainer.class)
                .setParameter("username", username)
                .getResultStream()
                .findFirst();
    }

    @Override
    public List<Trainer> findByUsernames(List<String> usernames) {
        log.debug("Finding list of trainers by usernames: {}", usernames);
        return em.createQuery(
                        "select t from Trainer t join fetch t.user u where u.username in :usernames",
                        Trainer.class)
                .setParameter("usernames", usernames)
                .getResultList();
    }

    @Override
    public List<Trainer> findNotAssignedToTrainee(String traineeUsername) {
        log.debug("Finding trainers not assigned to trainee with username: {}", traineeUsername);
        return em.createQuery("select t from Trainer t join fetch t.user u where t.id not in (select assigned.id from Trainee te join te.trainers assigned where te.user.username = :traineeUsername) and u.active = true", Trainer.class)
                .setParameter("traineeUsername", traineeUsername)
                .getResultList();
    }
}
