package com.example.gym.service;

import com.example.gym.dao.TrainerDao;
import com.example.gym.model.Trainer;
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
class TrainerServiceTest {
    @Mock
    private TrainerDao trainerDao;
    @Mock
    private CredentialsGenerator generator;
    @InjectMocks
    private TrainerService service;

    @Test
    void createSetsUsernamePasswordAndActive() {
        when(generator.generateUsername("Mike", "Brown")).thenReturn("Mike.Brown");
        when(generator.generatePassword()).thenReturn("abcde12345");
        when(trainerDao.create(any(Trainer.class))).thenAnswer(inv -> inv.getArgument(0));

        Trainer trainer = new Trainer();
        trainer.setFirstName("Mike");
        trainer.setLastName("Brown");

        Trainer created = service.create(trainer);

        assertEquals("Mike.Brown", created.getUsername());
        assertEquals("abcde12345", created.getPassword());
        assertTrue(created.isActive());
    }

    @Test
    void updateCallsDao() {
        Trainer trainer = new Trainer();
        trainer.setUserId(1L);
        when(trainerDao.update(trainer)).thenReturn(trainer);

        assertSame(trainer, service.update(trainer));
        verify(trainerDao).update(trainer);
    }

    @Test
    void selectReturnsTrainerFromDao() {
        Trainer trainer = new Trainer();
        when(trainerDao.findById(1L)).thenReturn(Optional.of(trainer));

        assertSame(trainer, service.select(1L).orElseThrow());
    }
}
