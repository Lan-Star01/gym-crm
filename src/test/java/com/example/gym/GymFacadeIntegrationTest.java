package com.example.gym;

import com.example.gym.config.AppConfig;
import com.example.gym.entity.Trainee;
import com.example.gym.entity.Trainer;
import com.example.gym.facade.GymFacade;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringJUnitConfig(AppConfig.class)
@TestPropertySource(properties = {
        "db.url=jdbc:h2:mem:gymtest;DB_CLOSE_DELAY=-1",
        "db.username=sa",
        "db.password=sa"
})
class GymFacadeIntegrationTest {

    @Autowired
    private GymFacade facade;

    private List<String> usernames(Collection<Trainer> trainers) {
        return trainers.stream().map(trainer -> trainer.getUser().getUsername()).toList();
    }

    @Test
    void registrationGeneratesUsernameAndPassword() {
        Trainee trainee = facade.registerTrainee("Anna", "Register", LocalDate.of(1995, 5, 10), "Main Street 1");

        assertEquals("Anna.Register", trainee.getUser().getUsername());
        assertEquals(10, trainee.getUser().getPassword().length());
        assertTrue(trainee.getUser().isActive());
    }

    @Test
    void duplicateNamesGetSerialNumberAcrossTraineesAndTrainers() {
        Trainer trainer = facade.registerTrainer("Sam", "Duplicate", "yoga");
        Trainee trainee = facade.registerTrainee("Sam", "Duplicate", null, null);

        assertEquals("Sam.Duplicate", trainer.getUser().getUsername());
        assertEquals("Sam.Duplicate1", trainee.getUser().getUsername());
    }

    @Test
    void registrationValidatesRequiredFields() {
        assertThrows(IllegalArgumentException.class, () -> facade.registerTrainee("", "Lee", null, null));
        assertThrows(IllegalArgumentException.class, () -> facade.registerTrainer("Mike", "Lee", null));
        assertThrows(IllegalArgumentException.class, () -> facade.registerTrainer("Mike", "Lee", "boxing"));
    }

    @Test
    void loginMatchesOnlyWithCorrectPassword() {
        Trainer trainer = facade.registerTrainer("Login", "Check", "fitness");
        String username = trainer.getUser().getUsername();
        String password = trainer.getUser().getPassword();

        assertTrue(facade.matchTrainerCredentials(username, password));
        assertFalse(facade.matchTrainerCredentials(username, "wrong"));
        assertFalse(facade.matchTrainerCredentials("Nobody.Here", password));
        assertThrows(SecurityException.class, () -> facade.getTrainerProfile(username, "wrong"));
    }

    @Test
    void changePasswordReplacesOldPassword() {
        Trainee trainee = facade.registerTrainee("Change", "Password", null, null);
        String username = trainee.getUser().getUsername();
        String oldPassword = trainee.getUser().getPassword();

        facade.changeTraineePassword(username, oldPassword, "brandNew123");

        assertFalse(facade.matchTraineeCredentials(username, oldPassword));
        assertTrue(facade.matchTraineeCredentials(username, "brandNew123"));
    }

    @Test
    void updateChangesProfiles() {
        Trainee trainee = facade.registerTrainee("Update", "Trainee", null, null);
        Trainer trainer = facade.registerTrainer("Update", "Trainer", "yoga");

        Trainee updatedTrainee = facade.updateTrainee(trainee.getUser().getUsername(),
                trainee.getUser().getPassword(), "Updated", "Person", LocalDate.of(2000, 1, 1), "New Street 5");
        Trainer updatedTrainer = facade.updateTrainer(trainer.getUser().getUsername(),
                trainer.getUser().getPassword(), "Changed", "Coach");

        assertEquals("Updated", updatedTrainee.getUser().getFirstName());
        assertEquals("New Street 5", updatedTrainee.getAddress());
        assertEquals("Changed", updatedTrainer.getUser().getFirstName());
        assertEquals("yoga", updatedTrainer.getSpecialization().getName());
    }

    @Test
    void activationIsNotIdempotent() {
        Trainee trainee = facade.registerTrainee("Toggle", "Trainee", null, null);
        Trainer trainer = facade.registerTrainer("Toggle", "Trainer", "yoga");
        String traineeUser = trainee.getUser().getUsername();
        String traineePass = trainee.getUser().getPassword();
        String trainerUser = trainer.getUser().getUsername();
        String trainerPass = trainer.getUser().getPassword();

        assertFalse(facade.toggleTraineeActive(traineeUser, traineePass));
        assertTrue(facade.toggleTraineeActive(traineeUser, traineePass));
        assertFalse(facade.toggleTrainerActive(trainerUser, trainerPass));
        assertTrue(facade.toggleTrainerActive(trainerUser, trainerPass));
    }

    @Test
    void trainersListAndTrainingSearchesWork() {
        Trainer trainer = facade.registerTrainer("Flow", "Coach", "yoga");
        Trainee trainee = facade.registerTrainee("Flow", "Student", LocalDate.of(1995, 5, 10), "Main Street 1");
        String trainerUser = trainer.getUser().getUsername();
        String trainerPass = trainer.getUser().getPassword();
        String traineeUser = trainee.getUser().getUsername();
        String traineePass = trainee.getUser().getPassword();

        assertTrue(usernames(facade.getUnassignedTrainers(traineeUser, traineePass)).contains(trainerUser));

        facade.updateTraineeTrainers(traineeUser, traineePass, List.of(trainerUser));

        assertFalse(usernames(facade.getUnassignedTrainers(traineeUser, traineePass)).contains(trainerUser));
        assertEquals(1, facade.getTraineeProfile(traineeUser, traineePass).getTrainers().size());
        assertEquals(1, facade.getTrainerProfile(trainerUser, trainerPass).getTrainees().size());

        facade.addTraining(traineeUser, traineePass, trainerUser, "Morning Yoga",
                LocalDate.of(2026, 12, 1), "yoga", 60);
        facade.addTraining(traineeUser, traineePass, trainerUser, "Evening Yoga",
                LocalDate.of(2026, 12, 10), "yoga", 45);

        LocalDate middle = LocalDate.of(2026, 12, 5);
        assertEquals(2, facade.getTraineeTrainings(traineeUser, traineePass, null, null, null, null).size());
        assertEquals(1, facade.getTraineeTrainings(traineeUser, traineePass, middle, null, null, null).size());
        assertEquals(1, facade.getTraineeTrainings(traineeUser, traineePass, null, middle, null, null).size());
        assertEquals(2, facade.getTraineeTrainings(traineeUser, traineePass, null, null, "Coach", null).size());
        assertEquals(0, facade.getTraineeTrainings(traineeUser, traineePass, null, null, "Nobody", null).size());
        assertEquals(2, facade.getTraineeTrainings(traineeUser, traineePass, null, null, null, "yoga").size());
        assertEquals(0, facade.getTraineeTrainings(traineeUser, traineePass, null, null, null, "Zumba").size());

        assertEquals(2, facade.getTrainerTrainings(trainerUser, trainerPass, null, null, null).size());
        assertEquals(1, facade.getTrainerTrainings(trainerUser, trainerPass, middle, null, null).size());
        assertEquals(2, facade.getTrainerTrainings(trainerUser, trainerPass, null, null, "Student").size());
        assertEquals(0, facade.getTrainerTrainings(trainerUser, trainerPass, null, null, "Nobody").size());

        LocalDate late = LocalDate.of(2026, 12, 31);
        LocalDate early = LocalDate.of(2026, 12, 1);
        assertThrows(IllegalArgumentException.class,
                () -> facade.getTraineeTrainings(traineeUser, traineePass, late, early, null, null));
    }

    @Test
    void addTrainingValidatesInput() {
        Trainer trainer = facade.registerTrainer("Valid", "Coach", "yoga");
        Trainee trainee = facade.registerTrainee("Valid", "Student", null, null);
        String trainerUser = trainer.getUser().getUsername();
        String traineeUser = trainee.getUser().getUsername();
        String traineePass = trainee.getUser().getPassword();
        LocalDate date = LocalDate.of(2026, 12, 1);

        assertThrows(IllegalArgumentException.class,
                () -> facade.addTraining(traineeUser, traineePass, "Ghost.Trainer", "Yoga", date, "yoga", 60));
        assertThrows(IllegalArgumentException.class,
                () -> facade.addTraining(traineeUser, traineePass, trainerUser, "Boxing", date, "boxing", 60));
        assertThrows(IllegalArgumentException.class,
                () -> facade.addTraining(traineeUser, traineePass, trainerUser, "Yoga", date, "yoga", 0));
        assertThrows(SecurityException.class,
                () -> facade.addTraining(traineeUser, "wrong", trainerUser, "Yoga", date, "yoga", 60));
    }

    @Test
    void deletingTraineeAlsoDeletesTheirTrainings() {
        Trainer trainer = facade.registerTrainer("Delete", "Coach", "yoga");
        Trainee trainee = facade.registerTrainee("Delete", "Student", null, null);
        String trainerUser = trainer.getUser().getUsername();
        String trainerPass = trainer.getUser().getPassword();
        String traineeUser = trainee.getUser().getUsername();
        String traineePass = trainee.getUser().getPassword();

        facade.updateTraineeTrainers(traineeUser, traineePass, List.of(trainerUser));
        facade.addTraining(traineeUser, traineePass, trainerUser, "Yoga", LocalDate.of(2026, 12, 1), "yoga", 60);
        assertEquals(1, facade.getTrainerTrainings(trainerUser, trainerPass, null, null, null).size());

        facade.deleteTrainee(traineeUser, traineePass);

        assertFalse(facade.matchTraineeCredentials(traineeUser, traineePass));
        assertEquals(0, facade.getTrainerTrainings(trainerUser, trainerPass, null, null, null).size());
        assertTrue(facade.matchTrainerCredentials(trainerUser, trainerPass));
    }
}
