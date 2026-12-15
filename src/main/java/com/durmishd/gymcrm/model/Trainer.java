package com.durmishd.gymcrm.model;

public class Trainer extends User {
    private TrainingType specialization;
    private Long userId;

    public Trainer() {
    }

    public TrainingType getSpecialization() {
        return specialization;
    }

    public void setSpecialization(TrainingType specialization) {
        this.specialization = specialization;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    @Override
    public String toString() {
        return "Trainer{" +
                "userId=" + userId +
                ", specialization=" + specialization +
                "} " + super.toString();
    }
}
