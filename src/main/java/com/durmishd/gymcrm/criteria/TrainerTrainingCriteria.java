package com.durmishd.gymcrm.criteria;

import java.time.LocalDate;

public record TrainerTrainingCriteria(LocalDate from, LocalDate to,
                                      String traineeName, String trainingType) {
}
