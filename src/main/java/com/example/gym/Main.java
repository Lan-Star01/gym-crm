package com.example.gym;

import com.example.gym.config.AppConfig;
import com.example.gym.entity.Trainee;
import com.example.gym.entity.Trainer;
import com.example.gym.facade.GymFacade;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.time.LocalDate;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        try (var context = new AnnotationConfigApplicationContext(AppConfig.class)) {
            GymFacade facade = context.getBean(GymFacade.class);

            Trainer trainer = facade.registerTrainer("Mike", "Brown", "yoga");
            String trainerUser = trainer.getUser().getUsername();
            String trainerPass = trainer.getUser().getPassword();
            System.out.println("Trainer: " + trainerUser + " / " + trainerPass);

            Trainee trainee = facade.registerTrainee("Anna", "Lee", LocalDate.of(1995, 5, 10), "Main Street 1");
            String traineeUser = trainee.getUser().getUsername();
            String traineePass = trainee.getUser().getPassword();
            System.out.println("Trainee: " + traineeUser + " / " + traineePass);

            System.out.println("Login ok: " + facade.matchTraineeCredentials(traineeUser, traineePass));
            System.out.println("Login with wrong password: " + facade.matchTraineeCredentials(traineeUser, "wrong"));

            facade.updateTraineeTrainers(traineeUser, traineePass, List.of(trainerUser));
            facade.addTraining(traineeUser, traineePass, trainerUser, "Morning Yoga", LocalDate.now(), "yoga", 60);
            System.out.println("Trainee trainings: "
                    + facade.getTraineeTrainings(traineeUser, traineePass, null, null, null, null).size());

            facade.deleteTrainee(traineeUser, traineePass);
            System.out.println("Login after delete: " + facade.matchTraineeCredentials(traineeUser, traineePass));
        }
    }
}
