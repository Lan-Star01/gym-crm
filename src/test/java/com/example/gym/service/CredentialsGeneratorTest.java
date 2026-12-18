package com.example.gym.service;

import com.example.gym.dao.TraineeDao;
import com.example.gym.dao.TrainerDao;
import com.example.gym.model.Trainee;
import com.example.gym.model.Trainer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CredentialsGeneratorTest {
    @Mock
    private TraineeDao traineeDao;
    @Mock
    private TrainerDao trainerDao;
    private CredentialsGenerator generator;

    @BeforeEach
    void setUp() {
        generator = new CredentialsGenerator();
        generator.setTraineeDao(traineeDao);
        generator.setTrainerDao(trainerDao);
    }

    @Test
    void usernameIsFirstNameDotLastNameWhenFree() {
        assertEquals("Jane.Doe", generator.generateUsername("Jane", "Doe"));
    }

    @Test
    void usernameGetsSerialNumberWhenTakenByTrainee() {
        Trainee existing = new Trainee();
        existing.setUsername("Jane.Doe");
        when(traineeDao.findAll()).thenReturn(List.of(existing));

        assertEquals("Jane.Doe1", generator.generateUsername("Jane", "Doe"));
    }

    @Test
    void usernameChecksTrainersAndTraineesTogether() {
        Trainee trainee = new Trainee();
        trainee.setUsername("Jane.Doe");
        Trainer trainer = new Trainer();
        trainer.setUsername("Jane.Doe1");
        when(traineeDao.findAll()).thenReturn(List.of(trainee));
        when(trainerDao.findAll()).thenReturn(List.of(trainer));

        assertEquals("Jane.Doe2", generator.generateUsername("Jane", "Doe"));
    }

    @Test
    void passwordHasTenCharacters() {
        assertEquals(10, generator.generatePassword().length());
    }

    @Test
    void passwordsAreRandom() {
        assertNotEquals(generator.generatePassword(), generator.generatePassword());
    }
}
