package com.durmishd.gymcrm.dao;

import com.durmishd.gymcrm.model.Trainer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TrainerDaoImplTest {

    private Map<Long, Trainer> storage;
    private TrainerDaoImpl dao;

    @BeforeEach
    void setUp() {
        storage = new HashMap<>();
        dao = new TrainerDaoImpl();
    }

    @Test
    void should_assignId1_when_storageIsEmpty() {
        dao.setStorage(storage);

        Trainer created = dao.create(new Trainer());

        assertEquals(1L, created.getUserId());
        assertSame(created, storage.get(1L));
    }

    @Test
    void should_assignIdAfterMaxKey_when_storageIsPrefilled() {
        storage.put(5L, trainer(5L));
        storage.put(2L, trainer(2L));
        dao.setStorage(storage);

        assertEquals(6L, dao.create(new Trainer()).getUserId());
    }

    @Test
    void should_returnTrainer_when_findByIdOfExisting() {
        Trainer existing = trainer(3L);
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
    void should_returnAllTrainers_when_findAll() {
        dao.setStorage(storage);
        Trainer first = dao.create(new Trainer());
        Trainer second = dao.create(new Trainer());

        List<Trainer> all = dao.findAll();

        assertEquals(2, all.size());
        assertTrue(all.contains(first));
        assertTrue(all.contains(second));
    }

    @Test
    void should_returnCopy_when_findAll() {
        dao.setStorage(storage);
        dao.create(new Trainer());

        List<Trainer> all = dao.findAll();
        dao.create(new Trainer());

        assertEquals(1, all.size());
        assertThrows(UnsupportedOperationException.class, () -> all.add(new Trainer()));
        assertEquals(2, storage.size());
    }

    @Test
    void should_throwIllegalArgument_when_updateWithNullId() {
        dao.setStorage(storage);

        assertThrows(IllegalArgumentException.class, () -> dao.update(new Trainer()));
    }

    @Test
    void should_throwIllegalArgument_when_updateWithMissingId() {
        dao.setStorage(storage);

        assertThrows(IllegalArgumentException.class, () -> dao.update(trainer(99L)));
        assertFalse(storage.containsKey(99L));
    }

    @Test
    void should_replaceStoredTrainer_when_updateExisting() {
        storage.put(1L, trainer(1L));
        dao.setStorage(storage);
        Trainer replacement = trainer(1L);

        Trainer result = dao.update(replacement);

        assertSame(replacement, result);
        assertSame(replacement, storage.get(1L));
    }

    private static Trainer trainer(Long id) {
        Trainer trainer = new Trainer();
        trainer.setUserId(id);
        return trainer;
    }
}
