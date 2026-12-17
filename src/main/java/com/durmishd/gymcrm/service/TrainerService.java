package com.durmishd.gymcrm.service;

import com.durmishd.gymcrm.model.Trainer;

import java.util.List;

public interface TrainerService {
    Trainer create(Trainer trainer);

    Trainer update(Trainer trainer);

    Trainer selectById(Long id);

    List<Trainer> selectAll();
}
