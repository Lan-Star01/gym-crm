package com.example.gym.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record UpdateTrainersRequest(
        @NotNull List<@NotBlank String> trainerUsernames) {
}
