package com.example.gym;

import com.example.gym.config.AppConfig;
import com.example.gym.facade.GymFacade;
import com.example.gym.model.Trainee;
import com.example.gym.model.Trainer;
import com.example.gym.model.Training;
import com.example.gym.model.TrainingType;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class SpringContextTest {

    @Test
    void storageIsFilledFromDataFile() {
        try (var context = new AnnotationConfigApplicationContext(AppConfig.class)) {
            GymFacade facade = context.getBean(GymFacade.class);

            assertTrue(facade.selectTrainee(1L).isPresent());
            assertTrue(facade.selectTrainer(2L).isPresent());
            assertTrue(facade.selectTraining(1L).isPresent());
        }
    }

    @Test
    void facadeCreatesUpdatesAndDeletesTrainee() {
        try (var context = new AnnotationConfigApplicationContext(AppConfig.class)) {
            GymFacade facade = context.getBean(GymFacade.class);

            Trainee trainee = new Trainee();
            trainee.setFirstName("Anna");
            trainee.setLastName("Lee");
            Trainee created = facade.createTrainee(trainee);

            assertEquals("Anna.Lee", created.getUsername());
            assertEquals(10, created.getPassword().length());

            created.setAddress("New Street 5");
            facade.updateTrainee(created);
            assertEquals("New Street 5",
                    facade.selectTrainee(created.getUserId()).orElseThrow().getAddress());

            facade.deleteTrainee(created.getUserId());
            assertTrue(facade.selectTrainee(created.getUserId()).isEmpty());
        }
    }

    @Test
    void facadeCreatesAndUpdatesTrainer() {
        try (var context = new AnnotationConfigApplicationContext(AppConfig.class)) {
            GymFacade facade = context.getBean(GymFacade.class);

            Trainer trainer = new Trainer();
            trainer.setFirstName("Mike");
            trainer.setLastName("Brown");
            trainer.setSpecialization(new TrainingType("yoga"));
            Trainer created = facade.createTrainer(trainer);

            assertEquals("Mike.Brown1", created.getUsername());

            created.setActive(false);
            facade.updateTrainer(created);
            assertFalse(facade.selectTrainer(created.getUserId()).orElseThrow().isActive());
        }
    }

    @Test
    void facadeCreatesTraining() {
        try (var context = new AnnotationConfigApplicationContext(AppConfig.class)) {
            GymFacade facade = context.getBean(GymFacade.class);

            Training training = new Training();
            training.setTraineeId(1L);
            training.setTrainerId(2L);
            training.setName("Evening Stretch");
            training.setType(new TrainingType("stretching"));
            training.setDate(LocalDate.of(2026, 12, 20));
            training.setDuration(45);
            Training created = facade.createTraining(training);

            assertEquals(2L, created.getId());
            assertTrue(facade.selectTraining(2L).isPresent());
        }
    }
}
