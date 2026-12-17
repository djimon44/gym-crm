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
import java.util.Objects;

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
        trainer.setPassword(passwordGenerator.generatePassword());
        trainer.setUsername(usernameGenerator.generateUsername(requireText(trainer.getFirstName(), "First name"), requireText(trainer.getLastName(), "Last name")));
        trainer.setActive(true);
        Trainer createdTrainer = trainerDao.create(trainer);
        log.info("Created trainer with username: {}", trainer.getUsername());
        return createdTrainer;
    }

    @Override
    public Trainer update(Trainer trainer) {
        if (trainer.getUserId() == null) {
            throw new IllegalArgumentException("Trainer userId is null");
        }
        Trainer existing = selectById(trainer.getUserId());
        existing.setFirstName(requireText(trainer.getFirstName(), "First name"));
        existing.setLastName(requireText(trainer.getLastName(), "Last name"));
        existing.setSpecialization(trainer.getSpecialization());
        trainerDao.update(existing);
        log.info("Updated trainer with id: {}", existing.getUserId());
        return existing;
    }

    @Override
    public Trainer selectById(Long id) {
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

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value;
    }
}
