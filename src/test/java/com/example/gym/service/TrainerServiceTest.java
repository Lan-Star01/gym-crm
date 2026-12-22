package com.example.gym.service;

import com.example.gym.dao.TrainerDao;
import com.example.gym.dao.TrainingDao;
import com.example.gym.entity.Trainer;
import com.example.gym.entity.Training;
import com.example.gym.entity.TrainingType;
import com.example.gym.entity.User;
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
class TrainerServiceTest {
    @Mock
    private TrainerDao trainerDao;
    @Mock
    private TrainingDao trainingDao;
    @Mock
    private CredentialsGenerator generator;
    @InjectMocks
    private TrainerService service;

    private Trainer trainer(String username, String password) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setActive(true);
        Trainer trainer = new Trainer();
        trainer.setUser(user);
        return trainer;
    }

    @Test
    void createUsesGeneratedCredentialsAndSpecialization() {
        TrainingType yoga = new TrainingType();
        yoga.setName("yoga");
        when(trainingDao.findTrainingType("yoga")).thenReturn(Optional.of(yoga));
        when(generator.generateUsername("Mike", "Brown")).thenReturn("Mike.Brown");
        when(generator.generatePassword()).thenReturn("abcde12345");
        when(trainerDao.save(any(Trainer.class))).thenAnswer(inv -> inv.getArgument(0));

        Trainer created = service.create("Mike", "Brown", "yoga");

        assertEquals("Mike.Brown", created.getUser().getUsername());
        assertEquals("abcde12345", created.getUser().getPassword());
        assertTrue(created.getUser().isActive());
        assertSame(yoga, created.getSpecialization());
    }

    @Test
    void createRejectsUnknownSpecialization() {
        when(trainingDao.findTrainingType("boxing")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> service.create("Mike", "Brown", "boxing"));
        verify(trainerDao, never()).save(any());
    }

    @Test
    void createRequiresSpecialization() {
        assertThrows(IllegalArgumentException.class, () -> service.create("Mike", "Brown", " "));
    }

    @Test
    void matchCredentialsIsTrueOnlyForCorrectPassword() {
        when(trainerDao.findByUsername("mike")).thenReturn(Optional.of(trainer("mike", "secret")));

        assertTrue(service.matchCredentials("mike", "secret"));
        assertFalse(service.matchCredentials("mike", "wrong"));
    }

    @Test
    void authenticateRejectsWrongPassword() {
        when(trainerDao.findByUsername("mike")).thenReturn(Optional.of(trainer("mike", "secret")));

        assertThrows(SecurityException.class, () -> service.authenticate("mike", "wrong"));
    }

    @Test
    void getProfileReturnsTrainerAfterLogin() {
        Trainer trainer = trainer("mike", "secret");
        when(trainerDao.findByUsername("mike")).thenReturn(Optional.of(trainer));

        assertSame(trainer, service.getProfile("mike", "secret"));
    }

    @Test
    void changePasswordStoresNewPassword() {
        Trainer trainer = trainer("mike", "secret");
        when(trainerDao.findByUsername("mike")).thenReturn(Optional.of(trainer));

        service.changePassword("mike", "secret", "newSecret");

        assertEquals("newSecret", trainer.getUser().getPassword());
    }

    @Test
    void updateChangesNames() {
        Trainer trainer = trainer("mike", "secret");
        when(trainerDao.findByUsername("mike")).thenReturn(Optional.of(trainer));
        when(trainerDao.update(trainer)).thenReturn(trainer);

        Trainer updated = service.update("mike", "secret", "Michael", "Black");

        assertEquals("Michael", updated.getUser().getFirstName());
        assertEquals("Black", updated.getUser().getLastName());
    }

    @Test
    void updateRequiresLastName() {
        assertThrows(IllegalArgumentException.class, () -> service.update("mike", "secret", "Michael", ""));
    }

    @Test
    void toggleActiveSwitchesStateOnEveryCall() {
        Trainer trainer = trainer("mike", "secret");
        when(trainerDao.findByUsername("mike")).thenReturn(Optional.of(trainer));

        assertFalse(service.toggleActive("mike", "secret"));
        assertTrue(service.toggleActive("mike", "secret"));
    }

    @Test
    void getTrainingsPassesCriteriaToDao() {
        LocalDate from = LocalDate.of(2026, 12, 1);
        LocalDate to = LocalDate.of(2026, 12, 31);
        when(trainerDao.findByUsername("mike")).thenReturn(Optional.of(trainer("mike", "secret")));
        when(trainingDao.findByTrainer("mike", from, to, "Anna")).thenReturn(List.of(new Training()));

        assertEquals(1, service.getTrainings("mike", "secret", from, to, "Anna").size());
    }

    @Test
    void getTrainingsRejectsInvalidPeriod() {
        LocalDate from = LocalDate.of(2026, 12, 10);
        LocalDate to = LocalDate.of(2026, 12, 1);

        assertThrows(IllegalArgumentException.class,
                () -> service.getTrainings("mike", "secret", from, to, null));
    }
}
