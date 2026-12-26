package com.example.gym.dto;

import com.example.gym.entity.Trainer;
import com.example.gym.entity.User;

import java.util.List;

public record TrainerProfileResponse(String username, String firstName, String lastName,
                                     TrainingTypeResponse specialization, Boolean isActive,
                                     List<TraineeSummaryResponse> trainees) {

    public static TrainerProfileResponse from(Trainer trainer) {
        User user = trainer.getUser();
        return new TrainerProfileResponse(user.getUsername(), user.getFirstName(), user.getLastName(),
                TrainingTypeResponse.from(trainer.getSpecialization()), user.isActive(),
                trainer.getTrainees().stream().map(TraineeSummaryResponse::from).toList());
    }
}
