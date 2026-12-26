package com.example.gym.dto;

import com.example.gym.entity.Trainer;
import com.example.gym.entity.User;

public record TrainerSummaryResponse(String username, String firstName, String lastName,
                                     TrainingTypeResponse specialization) {

    public static TrainerSummaryResponse from(Trainer trainer) {
        User user = trainer.getUser();
        return new TrainerSummaryResponse(user.getUsername(), user.getFirstName(), user.getLastName(),
                TrainingTypeResponse.from(trainer.getSpecialization()));
    }
}
