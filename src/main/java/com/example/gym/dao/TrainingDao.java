package com.example.gym.dao;

import com.example.gym.model.Training;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class TrainingDao {
    private static final Logger log = LoggerFactory.getLogger(TrainingDao.class);
    private Map<Long, Training> storage;

    @Autowired
    public void setStorage(Map<Long, Training> trainingStorage) {
        this.storage = trainingStorage;
    }

    public Training create(Training training) {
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
