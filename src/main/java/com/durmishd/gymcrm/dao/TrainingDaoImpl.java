package com.durmishd.gymcrm.dao;

import com.durmishd.gymcrm.model.Training;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class TrainingDaoImpl implements TrainingDao {
    @Override
    public Training create(Training training) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public Optional<Training> findById(Long id) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public List<Training> findAll() {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
