package com.durmishd.gymcrm.criteria;

import java.time.LocalDate;

public record TraineeTrainingCriteria(LocalDate from, LocalDate to,
                                      String trainerName, String trainingType) {
}
