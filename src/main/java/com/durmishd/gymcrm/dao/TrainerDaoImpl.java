package com.durmishd.gymcrm.dao;

import com.durmishd.gymcrm.model.Trainer;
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
public class TrainerDaoImpl implements TrainerDao {
    private static final Logger log = LoggerFactory.getLogger(TrainerDaoImpl.class);
    private Map<Long, Trainer> storage;
    private final AtomicLong idSequence = new AtomicLong();

    @Autowired
    public void setStorage(@Qualifier(StorageNames.TRAINERS) Map<Long, Trainer> storage) {
        this.storage = storage;
        long maxId = storage.keySet().stream()
                .mapToLong(Long::longValue)
                .max()
                .orElse(0L);
        idSequence.set(maxId);
    }

    @Override
    public Trainer create(Trainer trainer) {
        long id = idSequence.incrementAndGet();
        trainer.setUserId(id);
        storage.put(trainer.getUserId(), trainer);
        log.info("Trainer {} created", trainer.getUserId());
        return trainer;
    }

    @Override
    public Trainer update(Trainer trainer) {
        Long id = trainer.getUserId();
        if (id == null) {
            throw new IllegalArgumentException("Trainer ID cannot be null for update");
        }
        if (storage.replace(id, trainer) == null) {
            throw new IllegalArgumentException("Trainer with ID " + id + " does not exist");
        }
        log.info("Trainer {} updated", id);
        return trainer;
    }

    @Override
    public Optional<Trainer> findById(Long id) {
        Optional<Trainer> result = Optional.ofNullable(storage.get(id));
        log.debug("Trainer {} found: {}", id, result.isPresent() ? "Success" : "Failed");
        return result;
    }

    @Override
    public List<Trainer> findAll() {
        List<Trainer> result = List.copyOf(storage.values());
        log.debug("All trainers found: {}", result.size());
        return result;
    }
}
