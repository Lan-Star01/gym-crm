package com.example.gym.service;

import com.example.gym.dao.TraineeDao;
import com.example.gym.model.Trainee;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TraineeServiceTest {
    @Mock
    private TraineeDao traineeDao;
    @Mock
    private CredentialsGenerator generator;
    @InjectMocks
    private TraineeService service;

    @Test
    void createSetsUsernamePasswordAndActive() {
        when(generator.generateUsername("John", "Doe")).thenReturn("John.Doe");
        when(generator.generatePassword()).thenReturn("abcde12345");
        when(traineeDao.create(any(Trainee.class))).thenAnswer(inv -> inv.getArgument(0));

        Trainee trainee = new Trainee();
        trainee.setFirstName("John");
        trainee.setLastName("Doe");

        Trainee created = service.create(trainee);

        assertEquals("John.Doe", created.getUsername());
        assertEquals("abcde12345", created.getPassword());
        assertTrue(created.isActive());
    }

    @Test
    void deleteCallsDao() {
        service.delete(1L);
        verify(traineeDao).delete(1L);
    }

    @Test
    void selectReturnsTraineeFromDao() {
        Trainee trainee = new Trainee();
        when(traineeDao.findById(1L)).thenReturn(Optional.of(trainee));

        assertSame(trainee, service.select(1L).orElseThrow());
    }
}
