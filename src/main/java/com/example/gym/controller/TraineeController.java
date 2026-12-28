package com.example.gym.controller;

import com.example.gym.dto.ActivationRequest;
import com.example.gym.dto.CredentialsResponse;
import com.example.gym.dto.TraineeProfileResponse;
import com.example.gym.dto.TraineeRegistrationRequest;
import com.example.gym.dto.TraineeTrainingResponse;
import com.example.gym.dto.TrainerSummaryResponse;
import com.example.gym.dto.UpdateTraineeRequest;
import com.example.gym.dto.UpdateTrainersRequest;
import com.example.gym.entity.Trainee;
import com.example.gym.facade.GymFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/api/trainees")
@Tag(name = "Trainees")
public class TraineeController {
    private final GymFacade facade;

    public TraineeController(GymFacade facade) {
        this.facade = facade;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a trainee", description = "Returns the generated username and password")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Trainee registered"),
            @ApiResponse(responseCode = "400", description = "A required field is missing")})
    public CredentialsResponse register(@Valid @RequestBody TraineeRegistrationRequest request) {
        Trainee trainee = facade.registerTrainee(request.firstName(), request.lastName(),
                request.dateOfBirth(), request.address());
        return new CredentialsResponse(trainee.getUser().getUsername(), trainee.getUser().getPassword());
    }

    @GetMapping("/{username}")
    @Operation(summary = "Get trainee profile")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profile returned"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials"),
            @ApiResponse(responseCode = "404", description = "Trainee not found")})
    public TraineeProfileResponse getProfile(@PathVariable String username,
                                             @RequestHeader("Password") String password) {
        return TraineeProfileResponse.from(facade.getTraineeProfile(username, password));
    }

    @PutMapping("/{username}")
    @Operation(summary = "Update trainee profile", description = "The username cannot be changed")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profile updated"),
            @ApiResponse(responseCode = "400", description = "A required field is missing"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials"),
            @ApiResponse(responseCode = "404", description = "Trainee not found")})
    public TraineeProfileResponse update(@PathVariable String username,
                                         @RequestHeader("Password") String password,
                                         @Valid @RequestBody UpdateTraineeRequest request) {
        return TraineeProfileResponse.from(facade.updateTrainee(username, password, request.firstName(),
                request.lastName(), request.dateOfBirth(), request.address(), request.isActive()));
    }

    @DeleteMapping("/{username}")
    @Operation(summary = "Delete trainee profile", description = "Hard delete, including all trainings of the trainee")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profile deleted"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials"),
            @ApiResponse(responseCode = "404", description = "Trainee not found")})
    public void delete(@PathVariable String username, @RequestHeader("Password") String password) {
        facade.deleteTrainee(username, password);
    }

    @GetMapping("/{username}/unassigned-trainers")
    @Operation(summary = "Get active trainers not assigned to the trainee")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Trainers returned"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials"),
            @ApiResponse(responseCode = "404", description = "Trainee not found")})
    public List<TrainerSummaryResponse> getUnassignedTrainers(@PathVariable String username,
                                                              @RequestHeader("Password") String password) {
        return facade.getUnassignedTrainers(username, password).stream()
                .map(TrainerSummaryResponse::from).toList();
    }

    @PutMapping("/{username}/trainers")
    @Operation(summary = "Update the trainee's trainers list", description = "Replaces the whole list")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Trainers list updated"),
            @ApiResponse(responseCode = "400", description = "The list is missing"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials"),
            @ApiResponse(responseCode = "404", description = "Trainee or trainer not found")})
    public List<TrainerSummaryResponse> updateTrainers(@PathVariable String username,
                                                       @RequestHeader("Password") String password,
                                                       @Valid @RequestBody UpdateTrainersRequest request) {
        return facade.updateTraineeTrainers(username, password, request.trainerUsernames()).stream()
                .map(TrainerSummaryResponse::from).toList();
    }

    @GetMapping("/{username}/trainings")
    @Operation(summary = "Get the trainee's trainings", description = "All filters are optional")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Trainings returned"),
            @ApiResponse(responseCode = "400", description = "Invalid period"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials"),
            @ApiResponse(responseCode = "404", description = "Trainee not found")})
    public List<TraineeTrainingResponse> getTrainings(
            @PathVariable String username,
            @RequestHeader("Password") String password,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodTo,
            @RequestParam(required = false) String trainerName,
            @RequestParam(required = false) String trainingType) {
        return facade.getTraineeTrainings(username, password, periodFrom, periodTo, trainerName, trainingType)
                .stream().map(TraineeTrainingResponse::from).toList();
    }

    @PatchMapping("/{username}/active")
    @Operation(summary = "Activate or deactivate the trainee",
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
