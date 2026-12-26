package com.example.gym.service;

import com.example.gym.dao.TrainerDao;
import com.example.gym.dao.TrainingDao;
import com.example.gym.entity.Trainer;
import com.example.gym.entity.Training;
import com.example.gym.entity.TrainingType;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainerServiceTest {
    @Mock
    private TrainerDao trainerDao;
    @Mock
    private TrainingDao trainingDao;
    @Mock
    private UserService userService;
    @Mock
    private CredentialsGenerator generator;
    @InjectMocks
    private TrainerService service;

    private Trainer trainer(String username) {
        User user = new User();
        user.setUsername(username);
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
    void authenticateReturnsTrainerForValidCredentials() {
        Trainer trainer = trainer("mike");
        when(trainerDao.findByUsername("mike")).thenReturn(Optional.of(trainer));

        assertSame(trainer, service.authenticate("mike", "secret"));
        verify(userService).authenticate("mike", "secret");
    }

    @Test
    void authenticateRejectsInvalidCredentials() {
        when(userService.authenticate("mike", "wrong")).thenThrow(new AuthenticationFailedException("Invalid"));

        assertThrows(AuthenticationFailedException.class, () -> service.authenticate("mike", "wrong"));
        verifyNoInteractions(trainerDao);
    }

    @Test
    void authenticateFailsWhenUserIsNotATrainer() {
        when(trainerDao.findByUsername("john")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.authenticate("john", "secret"));
    }

    @Test
    void getProfileReturnsTrainer() {
        Trainer trainer = trainer("mike");
        when(trainerDao.findByUsername("mike")).thenReturn(Optional.of(trainer));

        assertSame(trainer, service.getProfile("mike", "secret"));
    }

    @Test
    void updateChangesNamesAndActiveFlag() {
        Trainer trainer = trainer("mike");
        when(trainerDao.findByUsername("mike")).thenReturn(Optional.of(trainer));
        when(trainerDao.update(trainer)).thenReturn(trainer);

        Trainer updated = service.update("mike", "secret", "Michael", "Black", false);

        assertEquals("Michael", updated.getUser().getFirstName());
        assertEquals("Black", updated.getUser().getLastName());
        assertFalse(updated.getUser().isActive());
    }

    @Test
    void updateRequiresLastName() {
        assertThrows(IllegalArgumentException.class, () -> service.update("mike", "secret", "Michael", "", true));
    }

    @Test
    void getTrainingsPassesCriteriaToDao() {
        LocalDate from = LocalDate.of(2026, 12, 1);
        LocalDate to = LocalDate.of(2026, 12, 31);
        when(trainerDao.findByUsername("mike")).thenReturn(Optional.of(trainer("mike")));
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
