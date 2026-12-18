package com.durmishd.gymcrm.dao;

import com.durmishd.gymcrm.model.Trainer;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class TrainerDaoImpl implements TrainerDao {
    @Override
    public Trainer create(Trainer trainer) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public Trainer update(Trainer trainer) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public Optional<Trainer> findById(Long id) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public List<Trainer> findAll() {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
