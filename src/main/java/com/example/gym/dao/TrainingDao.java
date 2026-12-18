package com.example.gym.dao;

import com.example.gym.model.Training;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class TrainingDao {
    private static final Logger log = LoggerFactory.getLogger(TrainingDao.class);
    private final Map<Long, Training> storage;

    public TrainingDao(Map<Long, Training> trainingStorage) {
        this.storage = trainingStorage;
    }

    public synchronized Training create(Training training) {
        long id = storage.keySet().stream().mapToLong(Long::longValue).max().orElse(0) + 1;
        training.setId(id);
        storage.put(id, training);
        log.info("Created training {}", id);
        return training;
    }

    public Optional<Training> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    public List<Training> findAll() {
        return new ArrayList<>(storage.values());
    }
}
