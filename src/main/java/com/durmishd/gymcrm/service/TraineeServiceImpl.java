package com.durmishd.gymcrm.service;

import com.durmishd.gymcrm.dao.TraineeDao;
import com.durmishd.gymcrm.dao.TrainerDao;
import com.durmishd.gymcrm.exceptions.EntityNotFoundException;
import com.durmishd.gymcrm.model.Trainee;
import com.durmishd.gymcrm.model.Trainer;
import com.durmishd.gymcrm.model.User;
import com.durmishd.gymcrm.util.PasswordGenerator;
import com.durmishd.gymcrm.util.UsernameGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static com.durmishd.gymcrm.util.Validation.requireText;

@Service
@Transactional(readOnly = true)
public class TraineeServiceImpl implements TraineeService {
    private static final Logger log = LoggerFactory.getLogger(TraineeServiceImpl.class);

    private TraineeDao dao;
    private TrainerDao trainerDao;
    private PasswordGenerator passwordGenerator;
    private UsernameGenerator usernameGenerator;

    @Autowired
    public void setTraineeDao(TraineeDao dao) {
        this.dao = dao;
    }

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
    @Transactional
    public Trainee create(Trainee trainee) {
        if (trainee == null) {
            throw new IllegalArgumentException("Trainee must not be null");
        }
        User user = trainee.getUser();
        if (user == null) {
            throw new IllegalArgumentException("Trainee user must not be null");
        }
        String firstName = requireText(user.getFirstName(), "First name");
        String lastName = requireText(user.getLastName(), "Last name");

        user.setPassword(passwordGenerator.generatePassword());
        user.setUsername(usernameGenerator.generateUsername(firstName, lastName));
        user.setActive(true);
        Trainee createdTrainee = dao.create(trainee);
        log.info("Created trainee with username: {}", user.getUsername());
        return createdTrainee;
    }

    @Override
    public Trainee selectByUsername(String username) {
        requireText(username, "Username");
        Trainee result = dao.findByUsername(username).orElseThrow(() -> {
            log.warn("Trainee not found with username: {}", username);
            return new EntityNotFoundException("Trainee not found with username: " + username);
        });
        log.debug("Trainee found with username: {}", username);
        return result;
    }

    @Override
    @Transactional
    public Trainee update(String username, Trainee changes) {
        requireText(username, "Username");
        if (changes == null || changes.getUser() == null) {
            throw new IllegalArgumentException("Trainee and its user must not be null");
        }
        String firstName = requireText(changes.getUser().getFirstName(), "First name");
        String lastName = requireText(changes.getUser().getLastName(), "Last name");

        Trainee existing = selectByUsername(username);
        existing.getUser().setFirstName(firstName);
        existing.getUser().setLastName(lastName);
        existing.setDateOfBirth(changes.getDateOfBirth());
        existing.setAddress(changes.getAddress());
        log.info("Updated trainee with username: {}", existing.getUser().getUsername());
        return existing;
    }

    @Override
    @Transactional
    public void delete(String username) {
        Trainee trainee = selectByUsername(username);
        dao.delete(trainee);
        log.info("Deleted trainee with username: {}", username);
    }

    @Override
    @Transactional
    public Set<Trainer> updateTrainers(String traineeUsername, List<String> trainerUsernames) {
        requireText(traineeUsername, "Trainee username");
        if (trainerUsernames == null) {
            throw new IllegalArgumentException("Trainer usernames must not be null");
        }
        trainerUsernames.forEach(username -> requireText(username, "Trainer username"));
        List<String> distinctUsernames = trainerUsernames.stream().distinct().toList();

        Trainee trainee = selectByUsername(traineeUsername);
        List<Trainer> found = distinctUsernames.isEmpty() ? List.of() : trainerDao.findByUsernames(distinctUsernames);
        Set<String> foundUsernames = found.stream()
                .map(trainer -> trainer.getUser().getUsername())
                .collect(Collectors.toSet());
        List<String> missing = distinctUsernames.stream()
                .filter(username -> !foundUsernames.contains(username))
                .toList();
        if (!missing.isEmpty()) {
            log.warn("Trainers not found with usernames: {}", missing);
            throw new EntityNotFoundException("Trainers not found with usernames: " + missing);
        }

        for (Trainer trainer : new ArrayList<>(trainee.getTrainers())) {
            trainee.removeTrainer(trainer);
        }
        found.forEach(trainee::addTrainer);
        log.info("Updated trainers of trainee {}: {}", traineeUsername, distinctUsernames);
        return Set.copyOf(trainee.getTrainers());
    }
}
