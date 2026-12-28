package com.example.gym.controller;

import com.example.gym.entity.Trainee;
import com.example.gym.entity.Trainer;
import com.example.gym.entity.Training;
import com.example.gym.entity.TrainingType;
import com.example.gym.entity.User;

import java.time.LocalDate;

final class TestData {

    private TestData() {
    }

    static TrainingType type(long id, String name) {
        TrainingType type = new TrainingType();
        type.setId(id);
        type.setName(name);
        return type;
    }

    static Trainee trainee(String username, String firstName, String lastName) {
        Trainee trainee = new Trainee();
        trainee.setUser(user(username, firstName, lastName));
        return trainee;
    }

    static Trainer trainer(String username, String firstName, String lastName, TrainingType specialization) {
        Trainer trainer = new Trainer();
        trainer.setUser(user(username, firstName, lastName));
        trainer.setSpecialization(specialization);
        return trainer;
    }

    static Training training(Trainee trainee, Trainer trainer, String name, LocalDate date) {
        Training training = new Training();
        training.setTrainee(trainee);
        training.setTrainer(trainer);
        training.setName(name);
        training.setDate(date);
        training.setTrainingType(trainer.getSpecialization());
        training.setDuration(60);
        return training;
    }

    private static User user(String username, String firstName, String lastName) {
        User user = new User();
        user.setUsername(username);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setPassword("secret");
        user.setActive(true);
        return user;
    }
}
