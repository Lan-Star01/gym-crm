package com.example.gym.dto;

import com.example.gym.entity.Trainee;
import com.example.gym.entity.User;

import java.time.LocalDate;
import java.util.List;

public record TraineeProfileResponse(String username, String firstName, String lastName,
                                     LocalDate dateOfBirth, String address, Boolean isActive,
                                     List<TrainerSummaryResponse> trainers) {

    public static TraineeProfileResponse from(Trainee trainee) {
        User user = trainee.getUser();
        return new TraineeProfileResponse(user.getUsername(), user.getFirstName(), user.getLastName(),
                trainee.getDateOfBirth(), trainee.getAddress(), user.isActive(),
                trainee.getTrainers().stream().map(TrainerSummaryResponse::from).toList());
    }
}
