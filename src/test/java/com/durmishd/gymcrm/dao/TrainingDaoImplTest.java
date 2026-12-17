package com.durmishd.gymcrm.dao;

import com.durmishd.gymcrm.model.Training;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TrainingDaoImplTest {

    private Map<Long, Training> storage;
    private TrainingDaoImpl dao;

    @BeforeEach
    void setUp() {
        storage = new HashMap<>();
        dao = new TrainingDaoImpl();
    }

    @Test
    void should_assignId1_when_storageIsEmpty() {
        dao.setStorage(storage);

        Training created = dao.create(new Training());

        assertEquals(1L, created.getTrainingId());
        assertSame(created, storage.get(1L));
    }

    @Test
    void should_assignIdAfterMaxKey_when_storageIsPrefilled() {
        storage.put(5L, training(5L));
        storage.put(2L, training(2L));
        dao.setStorage(storage);

        assertEquals(6L, dao.create(new Training()).getTrainingId());
    }

    @Test
    void should_returnTraining_when_findByIdOfExisting() {
        Training existing = training(3L);
        storage.put(3L, existing);
        dao.setStorage(storage);

        assertSame(existing, dao.findById(3L).orElseThrow());
    }

    @Test
    void should_returnEmpty_when_findByIdOfMissing() {
        dao.setStorage(storage);

        assertTrue(dao.findById(42L).isEmpty());
    }

    @Test
    void should_returnAllTrainings_when_findAll() {
        dao.setStorage(storage);
        Training first = dao.create(new Training());
        Training second = dao.create(new Training());

        List<Training> all = dao.findAll();

        assertEquals(2, all.size());
        assertTrue(all.contains(first));
        assertTrue(all.contains(second));
    }

    @Test
    void should_returnCopy_when_findAll() {
        dao.setStorage(storage);
        dao.create(new Training());

        List<Training> all = dao.findAll();
        dao.create(new Training());

        assertEquals(1, all.size());
        assertThrows(UnsupportedOperationException.class, () -> all.add(new Training()));
        assertEquals(2, storage.size());
    }

    private static Training training(Long id) {
        Training training = new Training();
        training.setTrainingId(id);
        return training;
    }
}
