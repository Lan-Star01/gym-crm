package com.example.gym;

import com.example.gym.config.AppConfig;
import com.example.gym.facade.GymFacade;
import com.example.gym.model.Trainee;
import com.example.gym.model.Trainer;
import com.example.gym.model.TrainingType;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import javax.sql.DataSource;

public class Main {
    public static void main(String[] args) throws Exception {
        try (var context = new AnnotationConfigApplicationContext(AppConfig.class)) {
//            GymFacade facade = context.getBean(GymFacade.class);
//
//            Trainee trainee = new Trainee();
//            trainee.setFirstName("Anna");
//            trainee.setLastName("Lee");
//            trainee = facade.createTrainee(trainee);
//            System.out.println("Created: " + trainee.getUsername() + " / " + trainee.getPassword());
//
//            System.out.println("Selected: " + facade.selectTrainee(1L).orElseThrow().getUsername());
//
//            Trainer trainer = new Trainer();
//            trainer.setFirstName("Mike");
//            trainer.setLastName("Brown");
//            trainer.setSpecialization(new TrainingType("yoga"));
//            trainer = facade.createTrainer(trainer);
//            System.out.println("Created: " + trainer.getUsername() + " / " + trainer.getPassword());
//
//            facade.deleteTrainee(trainee.getUserId());
//            System.out.println("Trainee still exists? " + facade.selectTrainee(trainee.getUserId()).isPresent());
            DataSource dataSource = context.getBean(DataSource.class);
            try (var connection = dataSource.getConnection()) {
                System.out.println("Database connected: " + connection.isValid(2));
            }
        }
    }
}
