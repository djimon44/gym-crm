package com.durmishd.gymcrm.dao;

import com.durmishd.gymcrm.model.Training;
import com.durmishd.gymcrm.storage.StorageNames;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class TrainingDaoImpl implements TrainingDao {
    private static final Logger log = LoggerFactory.getLogger(TrainingDaoImpl.class);
    private Map<Long, Training> storage;
    private final AtomicLong idSequence = new AtomicLong();

    @Autowired
    public void setStorage(@Qualifier(StorageNames.TRAININGS) Map<Long, Training> storage) {
        this.storage = storage;
        long maxId = storage.keySet().stream()
                .mapToLong(Long::longValue)
                .max()
                .orElse(0L);
        idSequence.set(maxId);
    }


    @Override
    public Training create(Training training) {
        long id = idSequence.incrementAndGet();
        training.setTrainingId(id);
        storage.put(training.getTrainingId(), training);
        log.info("Training {} created", training.getTrainingId());
        return training;
    }

    @Override
    public Optional<Training> findById(Long id) {
        Optional<Training> result = Optional.ofNullable(storage.get(id));
        log.debug("Training {} found: {}", id, result.isPresent() ? "Success" : "Failed");
        return result;
    }

    @Override
    public List<Training> findAll() {
        List<Training> result = List.copyOf(storage.values());
        log.debug("All trainings found: {}", result.size());
        return result;
    }
}
