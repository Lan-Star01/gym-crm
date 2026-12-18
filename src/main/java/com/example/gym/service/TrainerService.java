package com.example.gym.service;

import com.example.gym.dao.TrainerDao;
import com.example.gym.model.Trainer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class TrainerService {
    private static final Logger log = LoggerFactory.getLogger(TrainerService.class);
    private TrainerDao trainerDao;
    private CredentialsGenerator generator;

    @Autowired
    public void setTrainerDao(TrainerDao trainerDao) {
        this.trainerDao = trainerDao;
    }

    @Autowired
    public void setGenerator(CredentialsGenerator generator) {
        this.generator = generator;
    }

    public Trainer create(Trainer trainer) {
        trainer.setUsername(generator.generateUsername(trainer.getFirstName(), trainer.getLastName()));
        trainer.setPassword(generator.generatePassword());
        trainer.setActive(true);
        log.info("Creating trainer profile {}", trainer.getUsername());
        return trainerDao.create(trainer);
    }

    public Trainer update(Trainer trainer) {
        log.info("Updating trainer profile {}", trainer.getUserId());
        return trainerDao.update(trainer);
    }

    public Optional<Trainer> select(Long id) {
        return trainerDao.findById(id);
    }
}
