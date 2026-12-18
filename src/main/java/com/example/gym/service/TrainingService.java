package com.example.gym.service;

import com.example.gym.dao.TrainingDao;
import com.example.gym.model.Training;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class TrainingService {
    private static final Logger log = LoggerFactory.getLogger(TrainingService.class);
    private TrainingDao trainingDao;

    @Autowired
    public void setTrainingDao(TrainingDao trainingDao) {
        this.trainingDao = trainingDao;
    }

    public Training create(Training training) {
        log.info("Creating training {}", training.getName());
        return trainingDao.create(training);
    }

    public Optional<Training> select(Long id) {
        return trainingDao.findById(id);
    }
}
