package com.example.gym.service;

import com.example.gym.dao.TrainerDao;
import com.example.gym.dao.TrainingDao;
import com.example.gym.entity.Trainee;
import com.example.gym.entity.Trainer;
import com.example.gym.entity.Training;
import com.example.gym.entity.TrainingType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class TrainingService {
    private static final Logger log = LoggerFactory.getLogger(TrainingService.class);

    private final TrainingDao trainingDao;
    private final TrainerDao trainerDao;
    private final TraineeService traineeService;

    public TrainingService(TrainingDao trainingDao, TrainerDao trainerDao, TraineeService traineeService) {
        this.trainingDao = trainingDao;
        this.trainerDao = trainerDao;
        this.traineeService = traineeService;
    }

    @Transactional
    public Training addTraining(String traineeUsername, String traineePassword, String trainerUsername,
                                String name, LocalDate date, String trainingTypeName, int duration) {
        String trainingName = Validation.requireNotBlank(name, "Training name");
        Validation.requireNotNull(date, "Training date");
        String typeName = Validation.requireNotBlank(trainingTypeName, "Training type");
        String trainerName = Validation.requireNotBlank(trainerUsername, "Trainer username");
        Validation.requirePositive(duration, "Training duration");

        Trainee trainee = traineeService.authenticate(traineeUsername, traineePassword);
        Trainer trainer = trainerDao.findByUsername(trainerName)
                .orElseThrow(() -> new IllegalArgumentException("Trainer not found: " + trainerName));
        TrainingType type = trainingDao.findTrainingType(typeName)
                .orElseThrow(() -> new IllegalArgumentException("Unknown training type: " + typeName));

        Training training = new Training();
        training.setTrainee(trainee);
        training.setTrainer(trainer);
        training.setName(trainingName);
        training.setDate(date);
        training.setTrainingType(type);
        training.setDuration(duration);

        log.info("Adding training {} for trainee {} with trainer {}", trainingName, traineeUsername, trainerName);
        return trainingDao.save(training);
    }
}
