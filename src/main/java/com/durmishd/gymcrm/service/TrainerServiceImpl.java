package com.durmishd.gymcrm.service;

import com.durmishd.gymcrm.dao.TrainerDao;
import com.durmishd.gymcrm.exceptions.EntityNotFoundException;
import com.durmishd.gymcrm.model.Trainer;
import com.durmishd.gymcrm.util.PasswordGenerator;
import com.durmishd.gymcrm.util.UsernameGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.durmishd.gymcrm.util.Validation.requireText;

@Service
public class TrainerServiceImpl implements TrainerService {
    private static final Logger log = LoggerFactory.getLogger(TrainerServiceImpl.class);

    private TrainerDao trainerDao;
    private PasswordGenerator passwordGenerator;
    private UsernameGenerator usernameGenerator;

    @Autowired
    public void setTrainerDao(TrainerDao trainerDao) {
        this.trainerDao = trainerDao;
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
        String firstName = requireText(trainer.getFirstName(), "First name");
        String lastName = requireText(trainer.getLastName(), "Last name");

        trainer.setPassword(passwordGenerator.generatePassword());
        trainer.setUsername(usernameGenerator.generateUsername(firstName, lastName));
        trainer.setActive(true);
        Trainer createdTrainer = trainerDao.create(trainer);
        log.info("Created trainer with username: {}", trainer.getUsername());
        return createdTrainer;
    }

    @Override
    public Trainer update(Trainer trainer) {
        if (trainer == null || trainer.getUserId() == null) {
            throw new IllegalArgumentException("Trainer and its userId must not be null");
        }
        String firstName = requireText(trainer.getFirstName(), "First name");
        String lastName = requireText(trainer.getLastName(), "Last name");

        Trainer existing = selectById(trainer.getUserId());
        existing.setFirstName(firstName);
        existing.setLastName(lastName);
        existing.setSpecialization(trainer.getSpecialization());
        trainerDao.update(existing);
        log.info("Updated trainer with id: {}", existing.getUserId());
        return existing;
    }

    @Override
    public Trainer selectById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Id must not be null");
        }
        Trainer result = trainerDao.findById(id).orElseThrow(() -> new EntityNotFoundException("Trainer not found with id: " + id));
        log.debug("Trainer found with id: {}", id);
        return result;
    }

    @Override
    public List<Trainer> selectAll() {
        List<Trainer> result = trainerDao.findAll();
        log.debug("Found {} trainers", result.size());
        return result;
    }
}
