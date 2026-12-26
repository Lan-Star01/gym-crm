package com.example.gym.dto;

import com.example.gym.entity.Training;
import com.example.gym.entity.User;

import java.time.LocalDate;

public record TrainerTrainingResponse(String trainingName, LocalDate trainingDate, String trainingType,
                                      Integer trainingDuration, String traineeName) {

    public static TrainerTrainingResponse from(Training training) {
        User trainee = training.getTrainee().getUser();
        return new TrainerTrainingResponse(training.getName(), training.getDate(),
                training.getTrainingType().getName(), training.getDuration(),
                trainee.getFirstName() + " " + trainee.getLastName());
    }
}
