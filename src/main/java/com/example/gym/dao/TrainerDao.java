package com.example.gym.dao;

import com.example.gym.model.Trainer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class TrainerDao {
    private static final Logger log = LoggerFactory.getLogger(TrainerDao.class);
    private final Map<Long, Trainer> storage;

    public TrainerDao(Map<Long, Trainer> trainerStorage) {
        this.storage = trainerStorage;
    }

    public synchronized Trainer create(Trainer trainer) {
        long id = storage.keySet().stream().mapToLong(Long::longValue).max().orElse(0) + 1;
        trainer.setUserId(id);
        storage.put(id, trainer);
        log.info("Created trainer {}", id);
        return trainer;
    }

    public Trainer update(Trainer trainer) {
        if (!storage.containsKey(trainer.getUserId())) {
            throw new NoSuchElementException("Trainer not found: " + trainer.getUserId());
        }
        storage.put(trainer.getUserId(), trainer);
        log.info("Updated trainer {}", trainer.getUserId());
        return trainer;
    }

    public Optional<Trainer> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    public List<Trainer> findAll() {
        return new ArrayList<>(storage.values());
    }
}
