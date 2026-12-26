package com.example.gym.dto;

import com.example.gym.entity.Trainee;
import com.example.gym.entity.User;

public record TraineeSummaryResponse(String username, String firstName, String lastName) {

    public static TraineeSummaryResponse from(Trainee trainee) {
        User user = trainee.getUser();
        return new TraineeSummaryResponse(user.getUsername(), user.getFirstName(), user.getLastName());
    }
}
