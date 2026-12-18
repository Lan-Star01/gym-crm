package com.example.gym.service;

import com.example.gym.dao.TraineeDao;
import com.example.gym.model.Trainee;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class TraineeService {
    private static final Logger log = LoggerFactory.getLogger(TraineeService.class);
    private final TraineeDao traineeDao;
    private final CredentialsGenerator generator;

    public TraineeService(TraineeDao traineeDao, CredentialsGenerator generator) {
        this.traineeDao = traineeDao;
        this.generator = generator;
    }

    public Trainee create(Trainee trainee) {
        trainee.setUsername(generator.generateUsername(trainee.getFirstName(), trainee.getLastName()));
        trainee.setPassword(generator.generatePassword());
        trainee.setActive(true);
        log.info("Creating trainee profile {}", trainee.getUsername());
        return traineeDao.create(trainee);
    }

    public Trainee update(Trainee trainee) {
        log.info("Updating trainee profile {}", trainee.getUserId());
        return traineeDao.update(trainee);
    }

    public void delete(Long id) {
        log.info("Deleting trainee profile {}", id);
        traineeDao.delete(id);
    }

    public Optional<Trainee> select(Long id) {
        return traineeDao.findById(id);
    }
}
