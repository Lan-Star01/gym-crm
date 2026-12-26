package com.example.gym.service;

import com.example.gym.dao.TrainerDao;
import com.example.gym.dao.TrainingDao;
import com.example.gym.entity.Trainee;
import com.example.gym.entity.Trainer;
import com.example.gym.entity.Training;
import com.example.gym.entity.TrainingType;
import com.example.gym.exception.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainingServiceTest {
    @Mock
    private TrainingDao trainingDao;
    @Mock
    private TrainerDao trainerDao;
    @Mock
    private TraineeService traineeService;
    @InjectMocks
    private TrainingService service;

    @Test
    void addTrainingTakesTrainingTypeFromTrainerSpecialization() {
        Trainee trainee = new Trainee();
        TrainingType yoga = new TrainingType();
        yoga.setName("yoga");
        Trainer trainer = new Trainer();
        trainer.setSpecialization(yoga);
        LocalDate date = LocalDate.of(2026, 12, 1);
        when(traineeService.authenticate("anna", "secret")).thenReturn(trainee);
        when(trainerDao.findByUsername("mike")).thenReturn(Optional.of(trainer));
        when(trainingDao.save(any(Training.class))).thenAnswer(inv -> inv.getArgument(0));

        Training training = service.addTraining("anna", "secret", "mike", "Morning Yoga", date, 60);

        assertSame(trainee, training.getTrainee());
        assertSame(trainer, training.getTrainer());
        assertSame(yoga, training.getTrainingType());
        assertEquals("Morning Yoga", training.getName());
        assertEquals(date, training.getDate());
        assertEquals(60, training.getDuration());
    }

    @Test
    void addTrainingRejectsUnknownTrainer() {
        when(traineeService.authenticate("anna", "secret")).thenReturn(new Trainee());
        when(trainerDao.findByUsername("ghost")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () ->
                service.addTraining("anna", "secret", "ghost", "Yoga", LocalDate.now(), 60));
        verify(trainingDao, never()).save(any());
    }

    @Test
    void addTrainingRejectsMissingFields() {
        LocalDate date = LocalDate.now();

        assertThrows(IllegalArgumentException.class, () ->
                service.addTraining("anna", "secret", "mike", " ", date, 60));
        assertThrows(IllegalArgumentException.class, () ->
                service.addTraining("anna", "secret", "mike", "Yoga", null, 60));
        assertThrows(IllegalArgumentException.class, () ->
                service.addTraining("anna", "secret", " ", "Yoga", date, 60));
        assertThrows(IllegalArgumentException.class, () ->
                service.addTraining("anna", "secret", "mike", "Yoga", date, 0));
        verify(trainingDao, never()).save(any());
    }

    @Test
    void getTrainingTypesReturnsAllTypes() {
        List<TrainingType> types = List.of(new TrainingType(), new TrainingType());
        when(trainingDao.findAllTrainingTypes()).thenReturn(types);

        assertEquals(types, service.getTrainingTypes());
    }
}
