package com.durmishd.gymcrm.util;

import com.durmishd.gymcrm.dao.TraineeDao;
import com.durmishd.gymcrm.dao.TrainerDao;
import com.durmishd.gymcrm.model.Trainee;
import com.durmishd.gymcrm.model.Trainer;
import com.durmishd.gymcrm.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
public class UsernameGeneratorImpl implements UsernameGenerator {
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
    public String generateUsername(String firstName, String lastName) {
        return generateUnique(firstName + "." + lastName, collectTakenUsernames());
    }

    private Set<String> collectTakenUsernames() {
        return Stream.concat(
                        traineeDao.findAll().stream().map(Trainee::getUser),
                        trainerDao.findAll().stream().map(Trainer::getUser))
                .map(User::getUsername)
                .collect(Collectors.toSet());
    }

    static String generateUnique(String base, Set<String> taken) {
        if (!taken.contains(base)) {
            return base;
        }
        int i = 1;
        while (taken.contains(base + i)) {
            i++;
        }
        return base + i;
    }
}
