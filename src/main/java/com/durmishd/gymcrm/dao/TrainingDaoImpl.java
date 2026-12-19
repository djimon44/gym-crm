package com.durmishd.gymcrm.dao;

import com.durmishd.gymcrm.criteria.TraineeTrainingCriteria;
import com.durmishd.gymcrm.criteria.TrainerTrainingCriteria;
import com.durmishd.gymcrm.model.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Root;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class TrainingDaoImpl implements TrainingDao {
    private static final Logger log = LoggerFactory.getLogger(TrainingDaoImpl.class);

    @PersistenceContext
    private EntityManager em;

    @Override
    public Training create(Training training) {
        em.persist(training);
        log.debug("Training created with id: {}", training.getId());
        return training;
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Training> findTraineeTrainings(String traineeUsername, TraineeTrainingCriteria criteria) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Training> cq = cb.createQuery(Training.class);
        Root<Training> root = cq.from(Training.class);

        Join<Training, Trainee> traineeJoin = (Join<Training, Trainee>) root.<Training, Trainee>fetch("trainee");
        Join<Trainee, User> traineeUserJoin = (Join<Trainee, User>) traineeJoin.<Trainee, User>fetch("user");
        Join<Training, Trainer> trainerJoin = (Join<Training, Trainer>) root.<Training, Trainer>fetch("trainer");
        Join<Trainer, User> trainerUserJoin = (Join<Trainer, User>) trainerJoin.<Trainer, User>fetch("user");
        Join<Training, TrainingType> type = (Join<Training, TrainingType>) root.<Training, TrainingType>fetch("trainingType");

        log.debug("Finding trainee's trainings: {}", traineeUsername);
        log.debug("Applying criteria: {}", criteria);

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equal(traineeUserJoin.get("username"), traineeUsername));

        if (criteria.from() != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("trainingDate"), criteria.from()));
        }
        if (criteria.to() != null) {
            predicates.add(cb.lessThanOrEqualTo(root.get("trainingDate"), criteria.to()));
        }
        if (criteria.trainerName() != null) {
            predicates.add(cb.equal(trainerUserJoin.get("firstName"), criteria.trainerName()));
        }
        if (criteria.trainingType() != null) {
            predicates.add(cb.equal(type.get("name"), criteria.trainingType()));
        }

        cq.select(root)
                .where(predicates.toArray(Predicate[]::new))
                .orderBy(cb.asc(root.get("trainingDate")));

        return em.createQuery(cq).getResultList();
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Training> findTrainerTrainings(String trainerUsername, TrainerTrainingCriteria criteria) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Training> cq = cb.createQuery(Training.class);
        Root<Training> root = cq.from(Training.class);

        Join<Training, Trainer> trainerJoin = (Join<Training, Trainer>) root.<Training, Trainer>fetch("trainer");
        Join<Trainer, User> trainerUserJoin = (Join<Trainer, User>) trainerJoin.<Trainer, User>fetch("user");
        Join<Training, Trainee> traineeJoin = (Join<Training, Trainee>) root.<Training, Trainee>fetch("trainee");
        Join<Trainee, User> traineeUserJoin = (Join<Trainee, User>) traineeJoin.<Trainee, User>fetch("user");
        Join<Training, TrainingType> type = (Join<Training, TrainingType>) root.<Training, TrainingType>fetch("trainingType");

        log.debug("Finding trainer's trainings: {}", trainerUsername);
        log.debug("Applying criteria: {}", criteria);

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equal(trainerUserJoin.get("username"), trainerUsername));

        if (criteria.from() != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("trainingDate"), criteria.from()));
        }
        if (criteria.to() != null) {
            predicates.add(cb.lessThanOrEqualTo(root.get("trainingDate"), criteria.to()));
        }
        if (criteria.traineeName() != null) {
            predicates.add(cb.equal(traineeUserJoin.get("firstName"), criteria.traineeName()));
        }
        if (criteria.trainingType() != null) {
            predicates.add(cb.equal(type.get("name"), criteria.trainingType()));
        }

        cq.select(root)
                .where(predicates.toArray(Predicate[]::new))
                .orderBy(cb.asc(root.get("trainingDate")));

        return em.createQuery(cq).getResultList();
    }

}
