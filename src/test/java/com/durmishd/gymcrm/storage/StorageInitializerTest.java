package com.durmishd.gymcrm.storage;

import com.durmishd.gymcrm.model.Trainee;
import com.durmishd.gymcrm.model.Trainer;
import com.durmishd.gymcrm.model.Training;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StorageInitializerTest {

    private static final String DATA_FILE = "storage/test-data.csv";
    private static final String MALFORMED_FILE = "storage/malformed-data.csv";
    private static final String EMPTY_LAST_FIELD_FILE = "storage/empty-last-field.csv";

    private StorageInitializer initializer;

    @BeforeEach
    void setUp() {
        initializer = new StorageInitializer();
        initializer.setDataFile(new ClassPathResource(DATA_FILE));
    }

    @Test
    void should_loadOnlyTraineeRows_when_beanIsTraineesStorage() {
        Map<Long, Trainee> storage = new HashMap<>();

        Object result = initializer.postProcessAfterInitialization(storage, StorageNames.TRAINEES);

        assertSame(storage, result);
        assertEquals(2, storage.size());
        Trainee john = storage.get(1L);
        assertEquals("John.Smith", john.getUsername());
        assertEquals(LocalDate.of(1995, 3, 14), john.getDateOfBirth());
        assertEquals("Mary.Jones", storage.get(3L).getUsername());
    }

    @Test
    void should_loadOnlyTrainerRows_when_beanIsTrainersStorage() {
        Map<Long, Trainer> storage = new HashMap<>();

        Object result = initializer.postProcessAfterInitialization(storage, StorageNames.TRAINERS);

        assertSame(storage, result);
        assertEquals(1, storage.size());
        assertEquals("Anna.Lee", storage.get(2L).getUsername());
        assertEquals("Yoga", storage.get(2L).getSpecialization().getName());
    }

    @Test
    void should_loadOnlyTrainingRows_when_beanIsTrainingsStorage() {
        Map<Long, Training> storage = new HashMap<>();

        Object result = initializer.postProcessAfterInitialization(storage, StorageNames.TRAININGS);

        assertSame(storage, result);
        assertEquals(1, storage.size());
        Training training = storage.get(7L);
        assertEquals("Morning Yoga", training.getTrainingName());
        assertEquals(1L, training.getTraineeId());
        assertEquals(2L, training.getTrainerId());
    }

    @Test
    void should_loadTraineeWithEmptyAddress_when_lastColumnIsEmpty() {
        initializer.setDataFile(new ClassPathResource(EMPTY_LAST_FIELD_FILE));
        Map<Long, Trainee> storage = new HashMap<>();

        initializer.postProcessAfterInitialization(storage, StorageNames.TRAINEES);

        assertEquals(1, storage.size());
        Trainee nika = storage.get(4L);
        assertEquals("Nika.Kapanadze", nika.getUsername());
        assertEquals(LocalDate.of(1998, 5, 1), nika.getDateOfBirth());
        assertEquals("", nika.getAddress());
    }

    @Test
    void should_returnBeanUnchanged_when_beanNameIsNotAStorage() {
        Map<Long, Object> bean = new HashMap<>();

        Object result = initializer.postProcessAfterInitialization(bean, "someOtherBean");

        assertSame(bean, result);
        assertTrue(bean.isEmpty());
    }

    @Test
    void should_throwIllegalState_when_rowHasWrongFieldCount() {
        initializer.setDataFile(new ClassPathResource(MALFORMED_FILE));
        Map<Long, Trainee> storage = new HashMap<>();

        assertThrows(IllegalStateException.class,
                () -> initializer.postProcessAfterInitialization(storage, StorageNames.TRAINEES));
    }

    @Test
    void should_throwIllegalState_when_rowHasInvalidDate() {
        initializer.setDataFile(new ClassPathResource(MALFORMED_FILE));
        Map<Long, Training> storage = new HashMap<>();

        assertThrows(IllegalStateException.class,
                () -> initializer.postProcessAfterInitialization(storage, StorageNames.TRAININGS));
    }

    @Test
    void should_throwIllegalState_when_dataFileDoesNotExist() {
        initializer.setDataFile(new ClassPathResource("storage/does-not-exist.csv"));
        Map<Long, Trainer> storage = new HashMap<>();

        assertThrows(IllegalStateException.class,
                () -> initializer.postProcessAfterInitialization(storage, StorageNames.TRAINERS));
    }
}
