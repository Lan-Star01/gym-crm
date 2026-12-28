package com.example.gym.controller;

import com.example.gym.dto.AddTrainingRequest;
import com.example.gym.dto.TrainingTypeResponse;
import com.example.gym.facade.GymFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Trainings")
public class TrainingController {
    private final GymFacade facade;

    public TrainingController(GymFacade facade) {
        this.facade = facade;
    }

    @PostMapping("/trainings")
    @Operation(summary = "Add a training",
            description = "The Password header belongs to the trainee. The training type is the trainer's specialization")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Training added"),
            @ApiResponse(responseCode = "400", description = "A required field is missing or invalid"),
            @ApiResponse(responseCode = "401", description = "Invalid trainee credentials"),
            @ApiResponse(responseCode = "404", description = "Trainer not found")})
    public void addTraining(@RequestHeader("Password") String password,
                            @Valid @RequestBody AddTrainingRequest request) {
        facade.addTraining(request.traineeUsername(), password, request.trainerUsername(),
                request.trainingName(), request.trainingDate(), request.trainingDuration());
    }

    @GetMapping("/training-types")
    @Operation(summary = "Get the training types", description = "A constant list, no login needed")
    @ApiResponse(responseCode = "200", description = "Training types returned")
    public List<TrainingTypeResponse> getTrainingTypes() {
        return facade.getTrainingTypes().stream().map(TrainingTypeResponse::from).toList();
    }
}
