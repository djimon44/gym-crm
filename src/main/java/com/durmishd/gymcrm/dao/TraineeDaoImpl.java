package com.durmishd.gymcrm.dao;

import com.durmishd.gymcrm.model.Trainee;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class TraineeDaoImpl implements TraineeDao {
    @Override
    public Trainee create(Trainee trainee) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public Trainee update(Trainee trainee) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public Optional<Trainee> delete(Long id) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public Optional<Trainee> findById(Long id) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public List<Trainee> findAll() {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
