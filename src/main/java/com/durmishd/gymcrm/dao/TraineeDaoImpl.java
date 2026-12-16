package com.durmishd.gymcrm.dao;

import com.durmishd.gymcrm.model.Trainee;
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
public class TraineeDaoImpl implements TraineeDao {
    private static final Logger log = LoggerFactory.getLogger(TraineeDaoImpl.class);
    private Map<Long, Trainee> storage;
    private final AtomicLong idSequence = new AtomicLong();

    @Autowired
    public void setStorage(@Qualifier(StorageNames.TRAINEES) Map<Long, Trainee> storage) {
        this.storage = storage;
        long maxId = storage.keySet().stream()
                .mapToLong(Long::longValue)
                .max()
                .orElse(0L);
        idSequence.set(maxId);
    }

    @Override
    public Trainee create(Trainee trainee) {
        long id = idSequence.incrementAndGet();
        trainee.setUserId(id);
        storage.put(trainee.getUserId(), trainee);
        log.info("Trainee {} created", trainee.getUserId());
        return trainee;
    }

    @Override
    public Trainee update(Trainee trainee) {
        Long id = trainee.getUserId();
        if (id == null) {
            throw new IllegalArgumentException("Trainee ID cannot be null for update");
        }
        if (storage.replace(id, trainee) == null) {
            throw new IllegalArgumentException("Trainee with ID " + id + " does not exist");
        }
        log.info("Trainee {} updated", trainee.getUserId());
        return trainee;
    }

    @Override
    public Optional<Trainee> delete(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Trainee ID cannot be null for delete");
        }
        Optional<Trainee> result = Optional.ofNullable(storage.remove(id));
        if (result.isPresent()) {
            log.info("Trainee {} deleted", id);
        } else {
            log.warn("Trainee {} not found for deletion", id);
        }
        return result;
    }

    @Override
    public Optional<Trainee> findById(Long id) {
        Optional<Trainee> result = Optional.ofNullable(storage.get(id));
        log.debug("Trainee {} found: {}", id, result.isPresent() ? "Success" : "Failed");
        return result;
    }

    @Override
    public List<Trainee> findAll() {
        List<Trainee> result = List.copyOf(storage.values());
        log.debug("All trainees found: {}", result.size());
        return result;
    }
}
