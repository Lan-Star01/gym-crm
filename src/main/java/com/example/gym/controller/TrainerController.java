package com.example.gym.controller;

import com.example.gym.dto.ActivationRequest;
import com.example.gym.dto.CredentialsResponse;
import com.example.gym.dto.TrainerProfileResponse;
import com.example.gym.dto.TrainerRegistrationRequest;
import com.example.gym.dto.TrainerTrainingResponse;
import com.example.gym.dto.UpdateTrainerRequest;
import com.example.gym.entity.Trainer;
import com.example.gym.facade.GymFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/trainers")
@Tag(name = "Trainers")
public class TrainerController {
    private final GymFacade facade;

    public TrainerController(GymFacade facade) {
        this.facade = facade;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a trainer", description = "Returns the generated username and password")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Trainer registered"),
            @ApiResponse(responseCode = "400", description = "A required field is missing or the specialization is unknown")})
    public CredentialsResponse register(@Valid @RequestBody TrainerRegistrationRequest request) {
        Trainer trainer = facade.registerTrainer(request.firstName(), request.lastName(),
                request.specialization());
        return new CredentialsResponse(trainer.getUser().getUsername(), trainer.getUser().getPassword());
    }

    @GetMapping("/{username}")
    @Operation(summary = "Get trainer profile")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profile returned"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials"),
            @ApiResponse(responseCode = "404", description = "Trainer not found")})
    public TrainerProfileResponse getProfile(@PathVariable String username,
                                             @RequestHeader("Password") String password) {
        return TrainerProfileResponse.from(facade.getTrainerProfile(username, password));
    }

    @PutMapping("/{username}")
    @Operation(summary = "Update trainer profile",
            description = "The username and the specialization cannot be changed")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profile updated"),
            @ApiResponse(responseCode = "400", description = "A required field is missing"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials"),
            @ApiResponse(responseCode = "404", description = "Trainer not found")})
    public TrainerProfileResponse update(@PathVariable String username,
                                         @RequestHeader("Password") String password,
                                         @Valid @RequestBody UpdateTrainerRequest request) {
        return TrainerProfileResponse.from(facade.updateTrainer(username, password, request.firstName(),
                request.lastName(), request.isActive()));
    }

    @GetMapping("/{username}/trainings")
    @Operation(summary = "Get the trainer's trainings", description = "All filters are optional")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Trainings returned"),
            @ApiResponse(responseCode = "400", description = "Invalid period"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials"),
            @ApiResponse(responseCode = "404", description = "Trainer not found")})
    public List<TrainerTrainingResponse> getTrainings(
            @PathVariable String username,
            @RequestHeader("Password") String password,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodTo,
            @RequestParam(required = false) String traineeName) {
        return facade.getTrainerTrainings(username, password, periodFrom, periodTo, traineeName)
                .stream().map(TrainerTrainingResponse::from).toList();
    }

    @PatchMapping("/{username}/active")
    @Operation(summary = "Activate or deactivate the trainer",
            description = "Not idempotent: setting the state the profile already has returns 409")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Status changed"),
            @ApiResponse(responseCode = "400", description = "isActive is missing"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials"),
            @ApiResponse(responseCode = "409", description = "The profile already has this status")})
    public void changeActiveStatus(@PathVariable String username,
                                   @RequestHeader("Password") String password,
                                   @Valid @RequestBody ActivationRequest request) {
        facade.changeActiveStatus(username, password, request.isActive());
    }
}
