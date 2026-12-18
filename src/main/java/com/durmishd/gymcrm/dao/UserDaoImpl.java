package com.durmishd.gymcrm.dao;

import com.durmishd.gymcrm.model.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class UserDaoImpl implements UserDao {
    private static final Logger log = LoggerFactory.getLogger(UserDaoImpl.class);

    @PersistenceContext
    private EntityManager em;

    @Override
    public boolean existsByUsername(String username) {
        log.debug("Checking if username {} exists", username);
        Long count = em.createQuery(
                "SELECT COUNT(u) FROM User u WHERE u.username = :username",
                Long.class)
                .setParameter("username", username)
                .getSingleResult();
        return count > 0;
    }

    @Override
    public Optional<User> findByUsername(String username) {
        log.debug("Finding user by username: {}", username);
        return em.createQuery(
                "SELECT u FROM User u WHERE u.username = :username",
                User.class)
            .setParameter("username", username)
            .getResultStream()
            .findFirst();
    }
}
