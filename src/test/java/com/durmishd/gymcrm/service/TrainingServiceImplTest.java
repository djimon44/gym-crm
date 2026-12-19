package com.durmishd.gymcrm.service;

import com.durmishd.gymcrm.criteria.TraineeTrainingCriteria;
import com.durmishd.gymcrm.criteria.TrainerTrainingCriteria;
import com.durmishd.gymcrm.dao.TraineeDao;
import com.durmishd.gymcrm.dao.TrainerDao;
import com.durmishd.gymcrm.dao.TrainingDao;
import com.durmishd.gymcrm.dao.TrainingTypeDao;
import com.durmishd.gymcrm.exceptions.EntityNotFoundException;
import com.durmishd.gymcrm.model.Trainee;
import com.durmishd.gymcrm.model.Trainer;
import com.durmishd.gymcrm.model.Training;
import com.durmishd.gymcrm.model.TrainingType;
import com.durmishd.gymcrm.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
    @Mock
    private TrainingTypeDao trainingTypeDao;

    private TrainingServiceImpl service;
    private Training training;

    @BeforeEach
    void setUp() {
        service = new TrainingServiceImpl();
        service.setTrainingDao(trainingDao);
        service.setTraineeDao(traineeDao);
        service.setTrainerDao(trainerDao);
        service.setTrainingTypeDao(trainingTypeDao);
        training = validTraining();
    }

    @Test
    void should_createTrainingWithManagedReferences_when_allFieldsValidAndParticipantsExist() {
        Trainee managedTrainee = new Trainee();
        Trainer managedTrainer = new Trainer();
        TrainingType managedYoga = new TrainingType("Yoga");
        when(traineeDao.findByUsername("John.Smith")).thenReturn(Optional.of(managedTrainee));
        when(trainerDao.findByUsername("Anna.Lee")).thenReturn(Optional.of(managedTrainer));
        when(trainingTypeDao.findByName("Yoga")).thenReturn(Optional.of(managedYoga));
        when(trainingDao.create(training)).thenReturn(training);

        Training result = service.create("John.Smith", training);

        assertSame(training, result);
        assertSame(managedTrainee, result.getTrainee());
        assertSame(managedTrainer, result.getTrainer());
        assertSame(managedYoga, result.getTrainingType());
        verify(trainingDao).create(training);
    }

    @Test
    void should_throwIllegalArgument_when_trainingIsNull() {
        assertThrows(IllegalArgumentException.class, () -> service.create("John.Smith", null));
        verify(trainingDao, never()).create(any());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void should_throwIllegalArgument_when_traineeUsernameIsBlank(String traineeUsername) {
        assertThrows(IllegalArgumentException.class, () -> service.create(traineeUsername, training));
        verifyNoInteractions(traineeDao, trainerDao, trainingTypeDao, trainingDao);
    }

    @Test
    void should_throwIllegalArgument_when_trainerIsNull() {
        assertInvalid(t -> t.setTrainer(null));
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
        assertInvalid(t -> t.setDurationMinutes(null));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -30})
    void should_throwIllegalArgument_when_durationIsZeroOrNegative(int minutes) {
        assertInvalid(t -> t.setDurationMinutes(minutes));
    }

    @Test
    void should_throwEntityNotFound_when_traineeIsMissing() {
        when(traineeDao.findByUsername("John.Smith")).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.create("John.Smith", training));
        verify(trainingDao, never()).create(any());
    }

    @Test
    void should_throwEntityNotFound_when_trainerIsMissing() {
        when(traineeDao.findByUsername("John.Smith")).thenReturn(Optional.of(new Trainee()));
        when(trainerDao.findByUsername("Anna.Lee")).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.create("John.Smith", training));
        verify(trainingDao, never()).create(any());
    }

    @Test
    void should_passUsernameAndCriteriaUnchanged_when_findTraineeTrainings() {
        TraineeTrainingCriteria criteria = new TraineeTrainingCriteria(
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31), "Anna", "Yoga");
        List<Training> found = List.of(training);
        when(trainingDao.findTraineeTrainings("John.Smith", criteria)).thenReturn(found);

        assertSame(found, service.findTraineeTrainings("John.Smith", criteria));
        verify(trainingDao).findTraineeTrainings("John.Smith", criteria);
    }

    @Test
    void should_useAllNullCriteria_when_findTraineeTrainingsWithNullCriteria() {
        TraineeTrainingCriteria empty = new TraineeTrainingCriteria(null, null, null, null);
        when(trainingDao.findTraineeTrainings("John.Smith", empty)).thenReturn(List.of());

        service.findTraineeTrainings("John.Smith", null);

        verify(trainingDao).findTraineeTrainings("John.Smith", empty);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void should_throwIllegalArgument_when_findTraineeTrainingsWithBlankUsername(String username) {
        assertThrows(IllegalArgumentException.class, () -> service.findTraineeTrainings(username, null));
        verifyNoInteractions(trainingDao);
    }

    @Test
    void should_passUsernameAndCriteriaUnchanged_when_findTrainerTrainings() {
        TrainerTrainingCriteria criteria = new TrainerTrainingCriteria(
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31), "John", "Yoga");
        List<Training> found = List.of(training);
        when(trainingDao.findTrainerTrainings("Anna.Lee", criteria)).thenReturn(found);

        assertSame(found, service.findTrainerTrainings("Anna.Lee", criteria));
        verify(trainingDao).findTrainerTrainings("Anna.Lee", criteria);
    }

    @Test
    void should_useAllNullCriteria_when_findTrainerTrainingsWithNullCriteria() {
        TrainerTrainingCriteria empty = new TrainerTrainingCriteria(null, null, null, null);
        when(trainingDao.findTrainerTrainings("Anna.Lee", empty)).thenReturn(List.of());

        service.findTrainerTrainings("Anna.Lee", null);

        verify(trainingDao).findTrainerTrainings("Anna.Lee", empty);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void should_throwIllegalArgument_when_findTrainerTrainingsWithBlankUsername(String username) {
        assertThrows(IllegalArgumentException.class, () -> service.findTrainerTrainings(username, null));
        verifyNoInteractions(trainingDao);
    }

    private void assertInvalid(Consumer<Training> breakIt) {
        breakIt.accept(training);

        assertThrows(IllegalArgumentException.class, () -> service.create("John.Smith", training));
        verify(trainingDao, never()).create(any());
    }

    private static Training validTraining() {
        Trainer trainer = new Trainer();
        trainer.setUser(user("Anna.Lee"));

        Training training = new Training();
        training.setTrainer(trainer);
        training.setTrainingName("Morning Yoga");
        training.setTrainingType(new TrainingType("Yoga"));
        training.setTrainingDate(LocalDate.of(2026, 12, 1));
        training.setDurationMinutes(60);
        return training;
    }

    private static User user(String username) {
        User user = new User();
        user.setUsername(username);
        return user;
    }
}
