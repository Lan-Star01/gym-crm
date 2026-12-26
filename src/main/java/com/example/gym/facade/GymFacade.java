package com.example.gym.facade;

import com.example.gym.entity.Trainee;
import com.example.gym.entity.Trainer;
import com.example.gym.entity.Training;
import com.example.gym.entity.TrainingType;
import com.example.gym.service.TraineeService;
import com.example.gym.service.TrainerService;
import com.example.gym.service.TrainingService;
import com.example.gym.service.UserService;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Component
public class GymFacade {
    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final TrainingService trainingService;
    private final UserService userService;

    public GymFacade(TraineeService traineeService, TrainerService trainerService,
                     TrainingService trainingService, UserService userService) {
        this.traineeService = traineeService;
        this.trainerService = trainerService;
        this.trainingService = trainingService;
        this.userService = userService;
    }

    public Trainee registerTrainee(String firstName, String lastName, LocalDate dateOfBirth, String address) {
        return traineeService.create(firstName, lastName, dateOfBirth, address);
    }

    public Trainer registerTrainer(String firstName, String lastName, String specialization) {
        return trainerService.create(firstName, lastName, specialization);
    }

    public void login(String username, String password) {
        userService.authenticate(username, password);
    }

    public void changePassword(String username, String oldPassword, String newPassword) {
        userService.changePassword(username, oldPassword, newPassword);
    }

    public void changeActiveStatus(String username, String password, boolean active) {
        userService.changeActiveStatus(username, password, active);
    }

    public Trainee getTraineeProfile(String username, String password) {
        return traineeService.getProfile(username, password);
    }

    public Trainer getTrainerProfile(String username, String password) {
        return trainerService.getProfile(username, password);
    }

    public Trainee updateTrainee(String username, String password, String firstName, String lastName,
                                 LocalDate dateOfBirth, String address, boolean active) {
        return traineeService.update(username, password, firstName, lastName, dateOfBirth, address, active);
    }

    public Trainer updateTrainer(String username, String password, String firstName, String lastName,
                                 boolean active) {
        return trainerService.update(username, password, firstName, lastName, active);
    }

    public void deleteTrainee(String username, String password) {
        traineeService.delete(username, password);
    }

    public List<Training> getTraineeTrainings(String username, String password, LocalDate fromDate,
                                              LocalDate toDate, String trainerName, String trainingType) {
        return traineeService.getTrainings(username, password, fromDate, toDate, trainerName, trainingType);
    }

    public List<Training> getTrainerTrainings(String username, String password, LocalDate fromDate,
                                              LocalDate toDate, String traineeName) {
        return trainerService.getTrainings(username, password, fromDate, toDate, traineeName);
    }

    public Training addTraining(String traineeUsername, String traineePassword, String trainerUsername,
                                String name, LocalDate date, int duration) {
        return trainingService.addTraining(traineeUsername, traineePassword, trainerUsername,
                name, date, duration);
    }

    public List<Trainer> getUnassignedTrainers(String username, String password) {
        return traineeService.getUnassignedTrainers(username, password);
    }

    public Set<Trainer> updateTraineeTrainers(String username, String password, List<String> trainerUsernames) {
        return traineeService.updateTrainers(username, password, trainerUsernames);
    }

    public List<TrainingType> getTrainingTypes() {
        return trainingService.getTrainingTypes();
    }
}
