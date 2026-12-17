package com.durmishd.gymcrm.service;

import com.durmishd.gymcrm.dao.TraineeDao;
import com.durmishd.gymcrm.dao.TrainerDao;
import com.durmishd.gymcrm.dao.TrainingDao;
import com.durmishd.gymcrm.exceptions.EntityNotFoundException;
import com.durmishd.gymcrm.model.Trainee;
import com.durmishd.gymcrm.model.Trainer;
import com.durmishd.gymcrm.model.Training;
import com.durmishd.gymcrm.model.TrainingType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainingServiceImplTest {

    @Mock
    private TrainingDao trainingDao;
    @Mock
    private TraineeDao traineeDao;
    @Mock
    private TrainerDao trainerDao;

    private TrainingServiceImpl service;
    private Training training;

    @BeforeEach
    void setUp() {
        service = new TrainingServiceImpl();
        service.setTrainingDao(trainingDao);
        service.setTraineeDao(traineeDao);
        service.setTrainerDao(trainerDao);
        training = validTraining();
    }

    @Test
    void should_createTraining_when_allFieldsValidAndParticipantsExist() {
        when(traineeDao.findById(1L)).thenReturn(Optional.of(new Trainee()));
        when(trainerDao.findById(2L)).thenReturn(Optional.of(new Trainer()));
        when(trainingDao.create(training)).thenReturn(training);

        assertSame(training, service.create(training));
        verify(trainingDao).create(training);
    }

    @Test
    void should_throwIllegalArgument_when_trainingIsNull() {
        assertThrows(IllegalArgumentException.class, () -> service.create(null));
        verify(trainingDao, never()).create(any());
    }

    @Test
    void should_throwIllegalArgument_when_traineeIdIsNull() {
        assertInvalid(t -> t.setTraineeId(null));
    }

    @Test
    void should_throwIllegalArgument_when_trainerIdIsNull() {
        assertInvalid(t -> t.setTrainerId(null));
    }

    @Test
    void should_throwIllegalArgument_when_trainingNameIsNull() {
        assertInvalid(t -> t.setTrainingName(null));
    }

    @Test
    void should_throwIllegalArgument_when_trainingNameIsBlank() {
        assertInvalid(t -> t.setTrainingName("  "));
    }

    @Test
    void should_throwIllegalArgument_when_trainingTypeIsNull() {
        assertInvalid(t -> t.setTrainingType(null));
    }

    @Test
    void should_throwIllegalArgument_when_trainingDateIsNull() {
        assertInvalid(t -> t.setTrainingDate(null));
    }

    @Test
    void should_throwIllegalArgument_when_durationIsNull() {
        assertInvalid(t -> t.setDuration(null));
    }

    @ParameterizedTest
    @ValueSource(longs = {0, -30})
    void should_throwIllegalArgument_when_durationIsZeroOrNegative(long minutes) {
        assertInvalid(t -> t.setDuration(Duration.ofMinutes(minutes)));
    }

    @Test
    void should_throwEntityNotFound_when_traineeIsMissing() {
        when(traineeDao.findById(1L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.create(training));
        verify(trainingDao, never()).create(any());
    }

    @Test
    void should_throwEntityNotFound_when_trainerIsMissing() {
        when(traineeDao.findById(1L)).thenReturn(Optional.of(new Trainee()));
        when(trainerDao.findById(2L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.create(training));
        verify(trainingDao, never()).create(any());
    }

    @Test
    void should_throwIllegalArgument_when_selectByIdWithNull() {
        assertThrows(IllegalArgumentException.class, () -> service.selectById(null));
        verifyNoInteractions(trainingDao);
    }

    @Test
    void should_returnTraining_when_selectByIdOfExisting() {
        when(trainingDao.findById(1L)).thenReturn(Optional.of(training));

        assertSame(training, service.selectById(1L));
    }

    @Test
    void should_throwEntityNotFound_when_selectByIdOfMissing() {
        when(trainingDao.findById(1L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.selectById(1L));
    }

    @Test
    void should_delegateToDao_when_selectAll() {
        List<Training> all = List.of(training);
        when(trainingDao.findAll()).thenReturn(all);

        assertSame(all, service.selectAll());
    }

    private void assertInvalid(Consumer<Training> breakIt) {
        breakIt.accept(training);

        assertThrows(IllegalArgumentException.class, () -> service.create(training));
        verify(trainingDao, never()).create(any());
    }

    private static Training validTraining() {
        return new Training(1L, 2L, "Morning Yoga", new TrainingType("Yoga"),
                LocalDate.of(2026, 12, 1), Duration.ofMinutes(60), null);
    }
}
