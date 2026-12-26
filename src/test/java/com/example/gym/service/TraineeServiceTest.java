package com.example.gym.service;

import com.example.gym.dao.TraineeDao;
import com.example.gym.dao.TrainerDao;
import com.example.gym.dao.TrainingDao;
import com.example.gym.entity.Trainee;
import com.example.gym.entity.Trainer;
import com.example.gym.entity.Training;
import com.example.gym.entity.User;
import com.example.gym.exception.AuthenticationFailedException;
import com.example.gym.exception.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TraineeServiceTest {
    @Mock
    private TraineeDao traineeDao;
    @Mock
    private TrainerDao trainerDao;
    @Mock
    private TrainingDao trainingDao;
    @Mock
    private UserService userService;
    @Mock
    private CredentialsGenerator generator;
    @InjectMocks
    private TraineeService service;

    private Trainee trainee(String username) {
        User user = new User();
        user.setUsername(username);
        user.setActive(true);
        Trainee trainee = new Trainee();
        trainee.setUser(user);
        return trainee;
    }

    private Trainer trainer(String username) {
        User user = new User();
        user.setUsername(username);
        Trainer trainer = new Trainer();
        trainer.setUser(user);
        return trainer;
    }

    @Test
    void createGeneratesCredentialsAndActivatesProfile() {
        when(generator.generateUsername("John", "Doe")).thenReturn("John.Doe");
        when(generator.generatePassword()).thenReturn("abcde12345");
        when(traineeDao.save(any(Trainee.class))).thenAnswer(inv -> inv.getArgument(0));

        Trainee created = service.create("John", "Doe", LocalDate.of(1990, 1, 1), "Main Street 1");

        assertEquals("John.Doe", created.getUser().getUsername());
        assertEquals("abcde12345", created.getUser().getPassword());
        assertTrue(created.getUser().isActive());
        assertEquals("Main Street 1", created.getAddress());
    }

    @Test
    void createRequiresFirstName() {
        assertThrows(IllegalArgumentException.class, () -> service.create("", "Doe", null, null));
        verify(traineeDao, never()).save(any());
    }

    @Test
    void authenticateReturnsTraineeForValidCredentials() {
        Trainee trainee = trainee("john");
        when(traineeDao.findByUsername("john")).thenReturn(Optional.of(trainee));

        assertSame(trainee, service.authenticate("john", "secret"));
        verify(userService).authenticate("john", "secret");
    }

    @Test
    void authenticateRejectsInvalidCredentials() {
        when(userService.authenticate("john", "wrong")).thenThrow(new AuthenticationFailedException("Invalid"));

        assertThrows(AuthenticationFailedException.class, () -> service.authenticate("john", "wrong"));
        verifyNoInteractions(traineeDao);
    }

    @Test
    void authenticateFailsWhenUserIsNotATrainee() {
        when(traineeDao.findByUsername("mike")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.authenticate("mike", "secret"));
    }

    @Test
    void getProfileReturnsTrainee() {
        Trainee trainee = trainee("john");
        when(traineeDao.findByUsername("john")).thenReturn(Optional.of(trainee));

        assertSame(trainee, service.getProfile("john", "secret"));
    }

    @Test
    void updateChangesProfileFieldsAndActiveFlag() {
        Trainee trainee = trainee("john");
        when(traineeDao.findByUsername("john")).thenReturn(Optional.of(trainee));
        when(traineeDao.update(trainee)).thenReturn(trainee);

        Trainee updated = service.update("john", "secret", "Johnny", "Smith",
                LocalDate.of(1991, 2, 3), "New Street", false);

        assertEquals("Johnny", updated.getUser().getFirstName());
        assertEquals("Smith", updated.getUser().getLastName());
        assertEquals("New Street", updated.getAddress());
        assertEquals(LocalDate.of(1991, 2, 3), updated.getDateOfBirth());
        assertFalse(updated.getUser().isActive());
    }

    @Test
    void updateRequiresFirstName() {
        assertThrows(IllegalArgumentException.class,
                () -> service.update("john", "secret", " ", "Smith", null, null, true));
    }

    @Test
    void deleteRemovesTrainee() {
        Trainee trainee = trainee("john");
        when(traineeDao.findByUsername("john")).thenReturn(Optional.of(trainee));

        service.delete("john", "secret");

        verify(traineeDao).delete(trainee);
    }

    @Test
    void deleteWithInvalidCredentialsKeepsTrainee() {
        when(userService.authenticate("john", "wrong")).thenThrow(new AuthenticationFailedException("Invalid"));

        assertThrows(AuthenticationFailedException.class, () -> service.delete("john", "wrong"));
        verify(traineeDao, never()).delete(any());
    }

    @Test
    void getTrainingsRejectsInvalidPeriod() {
        LocalDate from = LocalDate.of(2026, 12, 10);
        LocalDate to = LocalDate.of(2026, 12, 1);

        assertThrows(IllegalArgumentException.class,
                () -> service.getTrainings("john", "secret", from, to, null, null));
    }

    @Test
    void getTrainingsPassesCriteriaToDao() {
        LocalDate from = LocalDate.of(2026, 12, 1);
        LocalDate to = LocalDate.of(2026, 12, 31);
        when(traineeDao.findByUsername("john")).thenReturn(Optional.of(trainee("john")));
        when(trainingDao.findByTrainee("john", from, to, "Mike", "yoga")).thenReturn(List.of(new Training()));

        List<Training> result = service.getTrainings("john", "secret", from, to, " Mike ", "yoga");
        service.getTrainings("john", "secret", null, null, "", "  ");

        assertEquals(1, result.size());
        verify(trainingDao).findByTrainee("john", null, null, null, null);
    }

    @Test
    void getUnassignedTrainersReturnsDaoResult() {
        List<Trainer> trainers = List.of(trainer("mike"));
        when(traineeDao.findByUsername("john")).thenReturn(Optional.of(trainee("john")));
        when(trainerDao.findActiveNotAssignedToTrainee("john")).thenReturn(trainers);

        assertEquals(trainers, service.getUnassignedTrainers("john", "secret"));
    }

    @Test
    void updateTrainersReplacesTrainersList() {
        Trainee trainee = trainee("john");
        trainee.getTrainers().add(trainer("old"));
        Trainer newTrainer = trainer("mike");
        when(traineeDao.findByUsername("john")).thenReturn(Optional.of(trainee));
        when(trainerDao.findAllByUsernames(Set.of("mike"))).thenReturn(List.of(newTrainer));

        Set<Trainer> result = service.updateTrainers("john", "secret", List.of("mike"));

        assertEquals(1, result.size());
        assertTrue(result.contains(newTrainer));
    }

    @Test
    void updateTrainersRejectsUnknownTrainer() {
        when(traineeDao.findByUsername("john")).thenReturn(Optional.of(trainee("john")));
        when(trainerDao.findAllByUsernames(Set.of("ghost"))).thenReturn(List.of());

        assertThrows(NotFoundException.class,
                () -> service.updateTrainers("john", "secret", List.of("ghost")));
    }

    @Test
    void updateTrainersRequiresTheList() {
        assertThrows(IllegalArgumentException.class, () -> service.updateTrainers("john", "secret", null));
    }
}
