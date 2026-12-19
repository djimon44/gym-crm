package com.durmishd.gymcrm.auth;


import com.durmishd.gymcrm.dao.TraineeDao;
import com.durmishd.gymcrm.dao.TrainerDao;
import com.durmishd.gymcrm.exceptions.AuthenticationException;
import com.durmishd.gymcrm.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Service
@Transactional(readOnly = true)
public class AuthenticationServiceImpl implements AuthenticationService {
    private static final Logger log = LoggerFactory.getLogger(AuthenticationServiceImpl.class);

    private TraineeDao traineeDao;
    private TrainerDao trainerDao;

    @Autowired
    public void setTraineeDao(TraineeDao traineeDao) {
        this.traineeDao = traineeDao;
    }

    @Autowired
    public void setTrainerDao(TrainerDao trainerDao) {
        this.trainerDao = trainerDao;
    }

    @Override
    public void authenticateTrainee(Credentials credentials) {
        validate(credentials);
        traineeDao.findByUsername(credentials.username())
                .filter(trainee -> passwordMatches(trainee.getUser(), credentials.password()))
                .orElseThrow(() -> {
                    log.warn("Authentication failed for trainee with username: {}", credentials.username());
                    return new AuthenticationException("Invalid username or password");
                });
    }

    @Override
    public void authenticateTrainer(Credentials credentials) {
        validate(credentials);
        trainerDao.findByUsername(credentials.username())
                .filter(trainer -> passwordMatches(trainer.getUser(), credentials.password()))
                .orElseThrow(() -> {
                    log.warn("Authentication failed for trainer with username: {}", credentials.username());
                    return new AuthenticationException("Invalid username or password");
                });
    }

    private boolean passwordMatches(User user, String rawPassword) {
        return MessageDigest.isEqual(user.getPassword().getBytes(StandardCharsets.UTF_8), rawPassword.getBytes(StandardCharsets.UTF_8));
    }

    private void validate(Credentials credentials) {
        if (credentials == null || credentials.username() == null || credentials.password() == null) {
            throw new IllegalArgumentException("Credentials, username and password must not be null");
        }
    }
}
