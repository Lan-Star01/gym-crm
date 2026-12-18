package com.example.gym.service;

import com.example.gym.dao.TrainingDao;
import com.example.gym.model.Training;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainingServiceTest {
    @Mock
    private TrainingDao trainingDao;
    @InjectMocks
    private TrainingService service;

    @Test
    void createCallsDao() {
        Training training = new Training();
        training.setName("Morning Yoga");
        when(trainingDao.create(training)).thenReturn(training);

        assertSame(training, service.create(training));
        verify(trainingDao).create(training);
    }

    @Test
    void selectReturnsTrainingFromDao() {
        Training training = new Training();
        when(trainingDao.findById(1L)).thenReturn(Optional.of(training));

        assertSame(training, service.select(1L).orElseThrow());
    }
}