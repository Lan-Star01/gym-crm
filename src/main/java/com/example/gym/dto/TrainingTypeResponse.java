package com.example.gym.dto;

import com.example.gym.entity.TrainingType;

public record TrainingTypeResponse(Long id, String name) {

    public static TrainingTypeResponse from(TrainingType type) {
        return new TrainingTypeResponse(type.getId(), type.getName());
    }
}
