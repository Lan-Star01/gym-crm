package com.example.gym.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ModelTest {

    @Test
    void traineeStoresAllFields() {
        Trainee trainee = new Trainee();
        trainee.setUserId(1L);
        trainee.setFirstName("John");
        trainee.setLastName("Smith");
        trainee.setUsername("John.Smith");
        trainee.setPassword("abcde12345");
        trainee.setActive(true);
        trainee.setDateOfBirth(LocalDate.of(1995, 5, 10));
        trainee.setAddress("Main Street 1");

        assertEquals(1L, trainee.getUserId());
        assertEquals("John", trainee.getFirstName());
        assertEquals("Smith", trainee.getLastName());
        assertEquals("John.Smith", trainee.getUsername());
        assertEquals("abcde12345", trainee.getPassword());
        assertTrue(trainee.isActive());
        assertEquals(LocalDate.of(1995, 5, 10), trainee.getDateOfBirth());
        assertEquals("Main Street 1", trainee.getAddress());
    }

    @Test
    void trainerStoresAllFields() {
        Trainer trainer = new Trainer();
        trainer.setUserId(2L);
        trainer.setSpecialization(new TrainingType("yoga"));

        assertEquals(2L, trainer.getUserId());
        assertEquals("yoga", trainer.getSpecialization().name());
    }

    @Test
    void trainingStoresAllFields() {
        Training training = new Training();
        training.setId(1L);
        training.setTraineeId(2L);
        training.setTrainerId(3L);
        training.setName("Morning Yoga");
        training.setType(new TrainingType("yoga"));
        training.setDate(LocalDate.of(2026, 12, 1));
        training.setDuration(60);

        assertEquals(1L, training.getId());
        assertEquals(2L, training.getTraineeId());
        assertEquals(3L, training.getTrainerId());
        assertEquals("Morning Yoga", training.getName());
        assertEquals("yoga", training.getType().name());
        assertEquals(LocalDate.of(2026, 12, 1), training.getDate());
        assertEquals(60, training.getDuration());
    }
}
