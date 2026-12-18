package com.durmishd.gymcrm.dao;

import com.durmishd.gymcrm.model.TrainingType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class TrainingTypeDaoImpl implements TrainingTypeDao {
    private static final Logger log = LoggerFactory.getLogger(TrainingTypeDaoImpl.class);

    @PersistenceContext
    private EntityManager em;


    @Override
    public Optional<TrainingType> findByName(String name) {
        log.debug("Finding training type by name: {}", name);
        return em.createQuery(
                        "select tt from TrainingType tt where tt.name = :name",
                        TrainingType.class)
                .setParameter("name", name)
                .getResultStream()
                .findFirst();
    }

    @Override
    public List<TrainingType> findAll() {
        log.debug("Loading all training types");
        return em.createQuery(
                        "select tt from TrainingType tt",
                        TrainingType.class)
                .getResultList();
    }
}
