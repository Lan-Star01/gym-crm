package com.example.gym.service;

import com.example.gym.dao.TrainerDao;
import com.example.gym.dao.TrainingDao;
import com.example.gym.entity.Trainer;
import com.example.gym.entity.Training;
import com.example.gym.entity.TrainingType;
import com.example.gym.entity.User;
import org.hibernate.Hibernate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class TrainerService {
    private static final Logger log = LoggerFactory.getLogger(TrainerService.class);

    private final TrainerDao trainerDao;
    private final TrainingDao trainingDao;
    private final CredentialsGenerator generator;

    public TrainerService(TrainerDao trainerDao, TrainingDao trainingDao, CredentialsGenerator generator) {
        this.trainerDao = trainerDao;
        this.trainingDao = trainingDao;
        this.generator = generator;
    }

    @Transactional
    public Trainer create(String firstName, String lastName, String specialization) {
        String first = Validation.requireNotBlank(firstName, "First name");
        String last = Validation.requireNotBlank(lastName, "Last name");
        String specializationName = Validation.requireNotBlank(specialization, "Specialization");

        TrainingType type = trainingDao.findTrainingType(specializationName)
                .orElseThrow(() -> new IllegalArgumentException("Unknown specialization: " + specializationName));

        User user = new User();
        user.setFirstName(first);
        user.setLastName(last);
        user.setUsername(generator.generateUsername(first, last));
        user.setPassword(generator.generatePassword());
        user.setActive(true);

        Trainer trainer = new Trainer();
        trainer.setUser(user);
        trainer.setSpecialization(type);

        log.info("Creating trainer profile {}", user.getUsername());
        return trainerDao.save(trainer);
    }

    @Transactional(readOnly = true)
    public boolean matchCredentials(String username, String password) {
        return trainerDao.findByUsername(username)
                .filter(trainer -> trainer.getUser().getPassword().equals(password))
                .isPresent();
    }

    @Transactional(readOnly = true)
    public Trainer authenticate(String username, String password) {
        log.debug("Authenticating trainer {}", username);
        return trainerDao.findByUsername(username)
                .filter(trainer -> trainer.getUser().getPassword().equals(password))
                .orElseThrow(() -> {
                    log.warn("Failed trainer authentication for {}", username);
                    return new SecurityException("Invalid username or password");
                });
    }

    @Transactional(readOnly = true)
    public Trainer getProfile(String username, String password) {
        Trainer trainer = authenticate(username, password);
        Hibernate.initialize(trainer.getTrainees());
        return trainer;
    }

    @Transactional
    public void changePassword(String username, String oldPassword, String newPassword) {
        Validation.requireNotBlank(newPassword, "New password");
        Trainer trainer = authenticate(username, oldPassword);
        trainer.getUser().setPassword(newPassword);
        log.info("Changed password of trainer {}", username);
    }

    @Transactional
    public Trainer update(String username, String password, String firstName, String lastName) {
        String first = Validation.requireNotBlank(firstName, "First name");
        String last = Validation.requireNotBlank(lastName, "Last name");
        Trainer trainer = authenticate(username, password);

        trainer.getUser().setFirstName(first);
        trainer.getUser().setLastName(last);

        Trainer updated = trainerDao.update(trainer);
        Hibernate.initialize(updated.getTrainees());
        log.info("Updated trainer profile {}", username);
        return updated;
    }

    @Transactional
    public boolean toggleActive(String username, String password) {
        Trainer trainer = authenticate(username, password);
        User user = trainer.getUser();
        user.setActive(!user.isActive());
        log.info("Trainer {} is now {}", username, user.isActive() ? "active" : "inactive");
        return user.isActive();
    }

    @Transactional(readOnly = true)
    public List<Training> getTrainings(String username, String password, LocalDate fromDate,
                                       LocalDate toDate, String traineeName) {
        Validation.requireValidPeriod(fromDate, toDate);
        authenticate(username, password);
        log.debug("Searching trainings of trainer {} from {} to {}", username, fromDate, toDate);
        return trainingDao.findByTrainer(username, fromDate, toDate, Validation.blankToNull(traineeName));
    }
}
