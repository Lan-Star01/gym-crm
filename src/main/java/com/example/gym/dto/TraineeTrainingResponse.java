package com.example.gym.dto;

import com.example.gym.entity.Training;
import com.example.gym.entity.User;

import java.time.LocalDate;

public record TraineeTrainingResponse(String trainingName, LocalDate trainingDate, String trainingType,
                                      Integer trainingDuration, String trainerName) {

    public static TraineeTrainingResponse from(Training training) {
        User trainer = training.getTrainer().getUser();
        return new TraineeTrainingResponse(training.getName(), training.getDate(),
                training.getTrainingType().getName(), training.getDuration(),
                trainer.getFirstName() + " " + trainer.getLastName());
    }
}
