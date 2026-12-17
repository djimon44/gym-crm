package com.durmishd.gymcrm.service;

import com.durmishd.gymcrm.dao.TraineeDao;
import com.durmishd.gymcrm.exceptions.EntityNotFoundException;
import com.durmishd.gymcrm.model.Trainee;
import com.durmishd.gymcrm.util.PasswordGenerator;
import com.durmishd.gymcrm.util.UsernameGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class TraineeServiceImpl implements TraineeService {
    private static final Logger log = LoggerFactory.getLogger(TraineeServiceImpl.class);

    private TraineeDao dao;
    private PasswordGenerator passwordGenerator;
    private UsernameGenerator usernameGenerator;

    @Autowired
    public void setTraineeDao(TraineeDao dao) {
        this.dao = dao;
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
    public Trainee create(Trainee trainee) {
        trainee.setPassword(passwordGenerator.generatePassword());
        trainee.setUsername(usernameGenerator.generateUsername(requireText(trainee.getFirstName(), "First name"), requireText(trainee.getLastName(), "Last name")));
        trainee.setActive(true);
        Trainee createdTrainee = dao.create(trainee);
        log.info("Created trainee with username: {}", trainee.getUsername());
        return createdTrainee;
    }

    @Override
    public Trainee update(Trainee trainee) {
        if (trainee.getUserId() == null) {
            throw new IllegalArgumentException("Trainee userId is null");
        }
        Trainee existing = selectById(trainee.getUserId());
        existing.setFirstName(requireText(trainee.getFirstName(), "First name"));
        existing.setLastName(requireText(trainee.getLastName(), "Last name"));
        existing.setDateOfBirth(trainee.getDateOfBirth());
        existing.setAddress(trainee.getAddress());
        dao.update(existing);
        log.info("Updated trainee with id: {}", existing.getUserId());
        return existing;
    }

    @Override
    public void delete(Long id) {
        Optional<Trainee> deleted = dao.delete(id);
        if (deleted.isPresent()) {
            log.info("Deleted trainee with id: {}", id);
        } else {
            throw new EntityNotFoundException("Trainee not found with id: " + id);
        }
    }

    @Override
    public Trainee selectById(Long id) {
        Trainee result = dao.findById(id).orElseThrow(() -> new EntityNotFoundException("Trainee not found with id: " + id));
        log.debug("Trainee found with id: {}", id);
        return result;
    }

    @Override
    public List<Trainee> selectAll() {
        List<Trainee> result = dao.findAll();
        log.debug("Found {} trainees", result.size());
        return result;
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value;
    }
}
