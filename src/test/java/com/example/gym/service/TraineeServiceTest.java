package com.example.gym.service;

import com.example.gym.dao.TraineeDao;
import com.example.gym.dao.TrainerDao;
import com.example.gym.dao.TrainingDao;
import com.example.gym.entity.Trainee;
import com.example.gym.entity.Trainer;
import com.example.gym.entity.Training;
import com.example.gym.entity.User;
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
    private CredentialsGenerator generator;
    @InjectMocks
    private TraineeService service;

    private Trainee trainee(String username, String password) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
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
    void matchCredentialsIsTrueOnlyForCorrectPassword() {
        when(traineeDao.findByUsername("john")).thenReturn(Optional.of(trainee("john", "secret")));

        assertTrue(service.matchCredentials("john", "secret"));
        assertFalse(service.matchCredentials("john", "wrong"));
    }

    @Test
    void authenticateRejectsWrongPassword() {
        when(traineeDao.findByUsername("john")).thenReturn(Optional.of(trainee("john", "secret")));

        assertThrows(SecurityException.class, () -> service.authenticate("john", "wrong"));
    }

    @Test
    void authenticateRejectsUnknownUser() {
        when(traineeDao.findByUsername("ghost")).thenReturn(Optional.empty());

        assertThrows(SecurityException.class, () -> service.authenticate("ghost", "secret"));
    }

    @Test
    void getProfileReturnsTraineeAfterLogin() {
        Trainee trainee = trainee("john", "secret");
        when(traineeDao.findByUsername("john")).thenReturn(Optional.of(trainee));

        assertSame(trainee, service.getProfile("john", "secret"));
    }

    @Test
    void changePasswordStoresNewPassword() {
        Trainee trainee = trainee("john", "secret");
        when(traineeDao.findByUsername("john")).thenReturn(Optional.of(trainee));

        service.changePassword("john", "secret", "newSecret");

        assertEquals("newSecret", trainee.getUser().getPassword());
    }

    @Test
    void changePasswordRejectsBlankPassword() {
        assertThrows(IllegalArgumentException.class, () -> service.changePassword("john", "secret", " "));
    }

    @Test
    void updateChangesProfileFields() {
        Trainee trainee = trainee("john", "secret");
        when(traineeDao.findByUsername("john")).thenReturn(Optional.of(trainee));
        when(traineeDao.update(trainee)).thenReturn(trainee);

        Trainee updated = service.update("john", "secret", "Johnny", "Smith", LocalDate.of(1991, 2, 3), "New Street");

        assertEquals("Johnny", updated.getUser().getFirstName());
        assertEquals("Smith", updated.getUser().getLastName());
        assertEquals("New Street", updated.getAddress());
    }

    @Test
    void toggleActiveSwitchesStateOnEveryCall() {
        Trainee trainee = trainee("john", "secret");
        when(traineeDao.findByUsername("john")).thenReturn(Optional.of(trainee));

        assertFalse(service.toggleActive("john", "secret"));
        assertTrue(service.toggleActive("john", "secret"));
    }

    @Test
    void deleteRemovesTrainee() {
        Trainee trainee = trainee("john", "secret");
        when(traineeDao.findByUsername("john")).thenReturn(Optional.of(trainee));

        service.delete("john", "secret");

        verify(traineeDao).delete(trainee);
    }

    @Test
    void deleteWithWrongPasswordKeepsTrainee() {
        when(traineeDao.findByUsername("john")).thenReturn(Optional.of(trainee("john", "secret")));

        assertThrows(SecurityException.class, () -> service.delete("john", "wrong"));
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
        when(traineeDao.findByUsername("john")).thenReturn(Optional.of(trainee("john", "secret")));
        when(trainingDao.findByTrainee("john", from, to, "Mike", "yoga")).thenReturn(List.of(new Training()));

        List<Training> result = service.getTrainings("john", "secret", from, to, " Mike ", "yoga");
        service.getTrainings("john", "secret", null, null, "", "  ");

        assertEquals(1, result.size());
        verify(trainingDao).findByTrainee("john", null, null, null, null);
    }

    @Test
    void getUnassignedTrainersReturnsDaoResult() {
        List<Trainer> trainers = List.of(trainer("mike"));
        when(traineeDao.findByUsername("john")).thenReturn(Optional.of(trainee("john", "secret")));
        when(trainerDao.findActiveNotAssignedToTrainee("john")).thenReturn(trainers);

        assertEquals(trainers, service.getUnassignedTrainers("john", "secret"));
    }

    @Test
    void updateTrainersReplacesTrainersList() {
        Trainee trainee = trainee("john", "secret");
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
        when(traineeDao.findByUsername("john")).thenReturn(Optional.of(trainee("john", "secret")));
        when(trainerDao.findAllByUsernames(Set.of("ghost"))).thenReturn(List.of());

        assertThrows(IllegalArgumentException.class,
                () -> service.updateTrainers("john", "secret", List.of("ghost")));
    }
}
