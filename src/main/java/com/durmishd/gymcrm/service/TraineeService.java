package com.durmishd.gymcrm.service;

import com.durmishd.gymcrm.model.Trainee;

import java.util.List;

public interface TraineeService {
    Trainee create(Trainee trainee);

    Trainee update(Trainee trainee);

    void delete(Long id);

    Trainee selectById(Long id);

    List<Trainee> selectAll();
}
