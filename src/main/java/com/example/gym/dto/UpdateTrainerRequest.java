package com.example.gym.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpdateTrainerRequest(
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotNull Boolean isActive) {
}
