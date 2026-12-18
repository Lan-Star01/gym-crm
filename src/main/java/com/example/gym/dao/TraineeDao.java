package com.example.gym.dao;

import com.example.gym.model.Trainee;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class TraineeDao {
    private static final Logger log = LoggerFactory.getLogger(TraineeDao.class);
    private Map<Long, Trainee> storage;

    @Autowired
    public void setStorage(Map<Long, Trainee> traineeStorage) {
        this.storage = traineeStorage;
    }

    public Trainee create(Trainee trainee) {
        long id = storage.keySet().stream().mapToLong(Long::longValue).max().orElse(0) + 1;
        trainee.setUserId(id);
        storage.put(id, trainee);
        log.info("Created trainee {}", id);
        return trainee;
    }

    public Trainee update(Trainee trainee) {
        if (!storage.containsKey(trainee.getUserId())) {
            throw new NoSuchElementException("Trainee not found: " + trainee.getUserId());
        }
        storage.put(trainee.getUserId(), trainee);
        log.info("Updated trainee {}", trainee.getUserId());
        return trainee;
    }

    public void delete(Long id) {
        if (storage.remove(id) != null) {
            log.info("Deleted trainee {}", id);
        }
    }

    public Optional<Trainee> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    public List<Trainee> findAll() {
        return new ArrayList<>(storage.values());
    }
}