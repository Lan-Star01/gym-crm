package com.example.gym.service;

import com.example.gym.dao.TraineeDao;
import com.example.gym.dao.TrainerDao;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CredentialsGeneratorTest {
    @Mock
    private TraineeDao traineeDao;
    @Mock
    private TrainerDao trainerDao;
    @InjectMocks
    private CredentialsGenerator generator;

    @Test
    void usernameIsFirstNameDotLastNameWhenFree() {
        assertEquals("Jane.Doe", generator.generateUsername("Jane", "Doe"));
    }

    @Test
    void usernameGetsSerialNumberWhenTakenByTrainee() {
        when(traineeDao.existsByUsername("Jane.Doe")).thenReturn(true);

        assertEquals("Jane.Doe1", generator.generateUsername("Jane", "Doe"));
    }

    @Test
    void usernameGetsSerialNumberWhenTakenByTrainer() {
        when(trainerDao.existsByUsername("Jane.Doe")).thenReturn(true);

        assertEquals("Jane.Doe1", generator.generateUsername("Jane", "Doe"));
    }

    @Test
    void usernameChecksTraineesAndTrainersTogether() {
        when(traineeDao.existsByUsername("Jane.Doe")).thenReturn(true);
        when(trainerDao.existsByUsername("Jane.Doe1")).thenReturn(true);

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
