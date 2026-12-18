package com.durmishd.gymcrm.service;

import com.durmishd.gymcrm.dao.TrainerDao;
import com.durmishd.gymcrm.dao.TrainingTypeDao;
import com.durmishd.gymcrm.exceptions.EntityNotFoundException;
import com.durmishd.gymcrm.model.Trainer;
import com.durmishd.gymcrm.model.TrainingType;
import com.durmishd.gymcrm.model.User;
import com.durmishd.gymcrm.util.PasswordGenerator;
import com.durmishd.gymcrm.util.UsernameGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static com.durmishd.gymcrm.util.Validation.requireText;

@Service
public class TrainerServiceImpl implements TrainerService {
    private static final Logger log = LoggerFactory.getLogger(TrainerServiceImpl.class);

    private TrainerDao trainerDao;
    private TrainingTypeDao trainingTypeDao;
    private PasswordGenerator passwordGenerator;
    private UsernameGenerator usernameGenerator;

    @Autowired
    public void setTrainerDao(TrainerDao trainerDao) {
        this.trainerDao = trainerDao;
    }

    @Autowired
    public void setTrainingTypeDao(TrainingTypeDao trainingTypeDao) {
        this.trainingTypeDao = trainingTypeDao;
    }

    @Autowired
    public void setPasswordGenerator(PasswordGenerator passwordGenerator) {
        this.passwordGenerator = passwordGenerator;
    }

    @Autowired
    public void setUsernameGenerator(UsernameGenerator usernameGenerator) {
        this.usernameGenerator = usernameGenerator;
    }

    @Override
    public Trainer create(Trainer trainer) {
        if (trainer == null) {
            throw new IllegalArgumentException("Trainer must not be null");
        }
        User user = trainer.getUser();
        if (user == null) {
            throw new IllegalArgumentException("Trainer user must not be null");
        }
        String firstName = requireText(user.getFirstName(), "First name");
        String lastName = requireText(user.getLastName(), "Last name");

        TrainingType specialization = trainer.getSpecialization();
        if (specialization == null) {
            throw new IllegalArgumentException("Specialization must not be null");
        }
        String specializationName = specialization.getName();
        trainer.setSpecialization(trainingTypeDao.findByName(specializationName).orElseThrow(() -> {
            log.warn("Training type not found with name: {}", specializationName);
            return new EntityNotFoundException("Training type not found with name: " + specializationName);
        }));

        user.setPassword(passwordGenerator.generatePassword());
        user.setUsername(usernameGenerator.generateUsername(firstName, lastName));
        user.setActive(true);
        Trainer createdTrainer = trainerDao.create(trainer);
        log.info("Created trainer with username: {}", user.getUsername());
        return createdTrainer;
    }

    @Override
    public Trainer selectByUsername(String username) {
        requireText(username, "Username");
        Trainer result = trainerDao.findByUsername(username).orElseThrow(() -> {
            log.warn("Trainer not found with username: {}", username);
            return new EntityNotFoundException("Trainer not found with username: " + username);
        });
        log.debug("Trainer found with username: {}", username);
        return result;
    }

    @Override
    public Trainer update(Trainer trainer) {
        if (trainer == null || trainer.getUser() == null) {
            throw new IllegalArgumentException("Trainer and its user must not be null");
        }
        String firstName = requireText(trainer.getUser().getFirstName(), "First name");
        String lastName = requireText(trainer.getUser().getLastName(), "Last name");

        Trainer existing = selectByUsername(trainer.getUser().getUsername());
        existing.getUser().setFirstName(firstName);
        existing.getUser().setLastName(lastName);
        existing.setSpecialization(trainer.getSpecialization());
        log.info("Updated trainer with username: {}", existing.getUser().getUsername());
        return existing;
    }
}
