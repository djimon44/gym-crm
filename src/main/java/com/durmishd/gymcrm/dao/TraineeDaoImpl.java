package com.durmishd.gymcrm.dao;

import com.durmishd.gymcrm.model.Trainee;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class TraineeDaoImpl implements TraineeDao {
    private static final Logger log = LoggerFactory.getLogger(TraineeDaoImpl.class);

    @PersistenceContext
    private EntityManager em;

    @Override
    public Trainee create(Trainee trainee) {
        em.persist(trainee);
        log.debug("Trainee created: {}", trainee.getUser().getUsername());
        return trainee;
    }

    @Override
    public Optional<Trainee> findByUsername(String username) {
        log.debug("Finding Trainee by username: {}", username);
        return em.createQuery("select t from Trainee t join fetch t.user u where u.username = :username", Trainee.class)
                .setParameter("username", username)
                .getResultStream().findFirst();

    }

    @Override
    public void delete(Trainee trainee) {
        em.remove(trainee);
        log.debug("Trainee deleted: {}", trainee.getUser().getUsername());
    }
}
