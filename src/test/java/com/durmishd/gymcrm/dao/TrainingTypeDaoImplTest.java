package com.durmishd.gymcrm.dao;

import com.durmishd.gymcrm.config.AppConfig;
import com.durmishd.gymcrm.model.TrainingType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringJUnitConfig(AppConfig.class)
@Transactional
class TrainingTypeDaoImplTest {

    @Autowired
    private TrainingTypeDao trainingTypeDao;

    @Test
    void should_returnFiveSeededTypes_when_findAll() {
        Set<String> names = trainingTypeDao.findAll().stream()
                .map(TrainingType::getName)
                .collect(Collectors.toSet());

        assertEquals(Set.of("Fitness", "Yoga", "Zumba", "Stretching", "Resistance"), names);
    }

    @Test
    void should_returnType_when_findByNameOfSeededType() {
        Optional<TrainingType> result = trainingTypeDao.findByName("Yoga");

        assertTrue(result.isPresent());
        assertEquals("Yoga", result.get().getName());
        assertNotNull(result.get().getId());
    }

    @Test
    void should_returnEmpty_when_findByNameOfUnknownType() {
        assertTrue(trainingTypeDao.findByName("Pilates").isEmpty());
    }
}
