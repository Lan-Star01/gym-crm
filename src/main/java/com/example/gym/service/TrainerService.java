package com.example.gym.service;

import com.example.gym.dao.TrainerDao;
import com.example.gym.dao.TrainingDao;
import com.example.gym.entity.Trainer;
import com.example.gym.entity.Training;
import com.example.gym.entity.TrainingType;
import com.example.gym.entity.User;
import com.example.gym.exception.NotFoundException;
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
    private final UserService userService;
    private final CredentialsGenerator generator;

    public TrainerService(TrainerDao trainerDao, TrainingDao trainingDao,
                          UserService userService, CredentialsGenerator generator) {
        this.trainerDao = trainerDao;
        this.trainingDao = trainingDao;
        this.userService = userService;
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
    public Trainer authenticate(String username, String password) {
        userService.authenticate(username, password);
        return trainerDao.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("Trainer not found: " + username));
    }

    @Transactional(readOnly = true)
    public Trainer getProfile(String username, String password) {
        Trainer trainer = authenticate(username, password);
        Hibernate.initialize(trainer.getTrainees());
        return trainer;
    }

    @Transactional
    public Trainer update(String username, String password, String firstName, String lastName, boolean active) {
        String first = Validation.requireNotBlank(firstName, "First name");
        String last = Validation.requireNotBlank(lastName, "Last name");
        Trainer trainer = authenticate(username, password);

        User user = trainer.getUser();
        user.setFirstName(first);
        user.setLastName(last);
        user.setActive(active);

        Trainer updated = trainerDao.update(trainer);
        Hibernate.initialize(updated.getTrainees());
        log.info("Updated trainer profile {}", username);
        return updated;
    }

    @Transactional(readOnly = true)
    public List<Training> getTrainings(String username, String password, LocalDate fromDate,
                                       LocalDate toDate, String traineeName) {
        Validation.requireValidPeriod(fromDate, toDate);
        authenticate(username, password);
        return trainingDao.findByTrainer(username, fromDate, toDate, Validation.blankToNull(traineeName));
    }
}
