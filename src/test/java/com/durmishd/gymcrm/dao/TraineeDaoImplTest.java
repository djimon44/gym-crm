package com.durmishd.gymcrm.dao;

import com.durmishd.gymcrm.model.Trainee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TraineeDaoImplTest {

    private Map<Long, Trainee> storage;
    private TraineeDaoImpl dao;

    @BeforeEach
    void setUp() {
        storage = new HashMap<>();
        dao = new TraineeDaoImpl();
    }

    @Test
    void should_assignId1_when_storageIsEmpty() {
        dao.setStorage(storage);

        Trainee created = dao.create(new Trainee());

        assertEquals(1L, created.getUserId());
        assertSame(created, storage.get(1L));
    }

    @Test
    void should_assignIdAfterMaxKey_when_storageIsPrefilled() {
        storage.put(5L, trainee(5L));
        storage.put(2L, trainee(2L));
        dao.setStorage(storage);

        assertEquals(6L, dao.create(new Trainee()).getUserId());
        assertEquals(7L, dao.create(new Trainee()).getUserId());
    }

    @Test
    void should_returnTrainee_when_findByIdOfExisting() {
        Trainee existing = trainee(3L);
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
    void should_returnAllTrainees_when_findAll() {
        dao.setStorage(storage);
        Trainee first = dao.create(new Trainee());
        Trainee second = dao.create(new Trainee());

        List<Trainee> all = dao.findAll();

        assertEquals(2, all.size());
        assertTrue(all.contains(first));
        assertTrue(all.contains(second));
    }

    @Test
    void should_returnCopy_when_findAll() {
        dao.setStorage(storage);
        dao.create(new Trainee());

        List<Trainee> all = dao.findAll();
        dao.create(new Trainee());

        assertEquals(1, all.size());
        assertThrows(UnsupportedOperationException.class, () -> all.add(new Trainee()));
        assertEquals(2, storage.size());
    }

    @Test
    void should_throwIllegalArgument_when_updateWithNullId() {
        dao.setStorage(storage);

        assertThrows(IllegalArgumentException.class, () -> dao.update(new Trainee()));
    }

    @Test
    void should_throwIllegalArgument_when_updateWithMissingId() {
        dao.setStorage(storage);

        assertThrows(IllegalArgumentException.class, () -> dao.update(trainee(99L)));
        assertFalse(storage.containsKey(99L));
    }

    @Test
    void should_replaceStoredTrainee_when_updateExisting() {
        storage.put(1L, trainee(1L));
        dao.setStorage(storage);
        Trainee replacement = trainee(1L);
        replacement.setAddress("Batumi");

        Trainee result = dao.update(replacement);

        assertSame(replacement, result);
        assertSame(replacement, storage.get(1L));
    }

    @Test
    void should_returnDeletedTrainee_when_deleteExisting() {
        Trainee existing = trainee(1L);
        storage.put(1L, existing);
        dao.setStorage(storage);

        Optional<Trainee> deleted = dao.delete(1L);

        assertSame(existing, deleted.orElseThrow());
        assertFalse(storage.containsKey(1L));
    }

    @Test
    void should_returnEmpty_when_deleteMissing() {
        dao.setStorage(storage);

        assertTrue(dao.delete(1L).isEmpty());
    }

    @Test
    void should_throwIllegalArgument_when_deleteWithNullId() {
        dao.setStorage(storage);

        assertThrows(IllegalArgumentException.class, () -> dao.delete(null));
    }

    private static Trainee trainee(Long id) {
        Trainee trainee = new Trainee();
        trainee.setUserId(id);
        return trainee;
    }
}
