package com.example.gym.service;

import com.example.gym.dao.TraineeDao;
import com.example.gym.dao.TrainerDao;
import com.example.gym.dao.TrainingDao;
import com.example.gym.entity.Trainee;
import com.example.gym.entity.Trainer;
import com.example.gym.entity.Training;
import com.example.gym.entity.User;
import org.hibernate.Hibernate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class TraineeService {
    private static final Logger log = LoggerFactory.getLogger(TraineeService.class);

    private final TraineeDao traineeDao;
    private final TrainerDao trainerDao;
    private final TrainingDao trainingDao;
    private final CredentialsGenerator generator;

    public TraineeService(TraineeDao traineeDao, TrainerDao trainerDao, TrainingDao trainingDao,
                          CredentialsGenerator generator) {
        this.traineeDao = traineeDao;
        this.trainerDao = trainerDao;
        this.trainingDao = trainingDao;
        this.generator = generator;
    }

    @Transactional
    public Trainee create(String firstName, String lastName, LocalDate dateOfBirth, String address) {
        String first = Validation.requireNotBlank(firstName, "First name");
        String last = Validation.requireNotBlank(lastName, "Last name");

        User user = new User();
        user.setFirstName(first);
        user.setLastName(last);
        user.setUsername(generator.generateUsername(first, last));
        user.setPassword(generator.generatePassword());
        user.setActive(true);

        Trainee trainee = new Trainee();
        trainee.setUser(user);
        trainee.setDateOfBirth(dateOfBirth);
        trainee.setAddress(address);

        log.info("Creating trainee profile {}", user.getUsername());
        return traineeDao.save(trainee);
    }

    @Transactional(readOnly = true)
    public boolean matchCredentials(String username, String password) {
        return traineeDao.findByUsername(username)
                .filter(trainee -> trainee.getUser().getPassword().equals(password))
                .isPresent();
    }

    @Transactional(readOnly = true)
    public Trainee authenticate(String username, String password) {
        log.debug("Authenticating trainee {}", username);
        return traineeDao.findByUsername(username)
                .filter(trainee -> trainee.getUser().getPassword().equals(password))
                .orElseThrow(() -> {
                    log.warn("Failed trainee authentication for {}", username);
                    return new SecurityException("Invalid username or password");
                });
    }

    @Transactional(readOnly = true)
    public Trainee getProfile(String username, String password) {
        Trainee trainee = authenticate(username, password);
        Hibernate.initialize(trainee.getTrainers());
        return trainee;
    }

    @Transactional
    public void changePassword(String username, String oldPassword, String newPassword) {
        Validation.requireNotBlank(newPassword, "New password");
        Trainee trainee = authenticate(username, oldPassword);
        trainee.getUser().setPassword(newPassword);
        log.info("Changed password of trainee {}", username);
    }

    @Transactional
    public Trainee update(String username, String password, String firstName, String lastName,
                          LocalDate dateOfBirth, String address) {
        String first = Validation.requireNotBlank(firstName, "First name");
        String last = Validation.requireNotBlank(lastName, "Last name");
        Trainee trainee = authenticate(username, password);

        trainee.getUser().setFirstName(first);
        trainee.getUser().setLastName(last);
        trainee.setDateOfBirth(dateOfBirth);
        trainee.setAddress(address);

        Trainee updated = traineeDao.update(trainee);
        Hibernate.initialize(updated.getTrainers());
        log.info("Updated trainee profile {}", username);
        return updated;
    }

    @Transactional
    public boolean toggleActive(String username, String password) {
        Trainee trainee = authenticate(username, password);
        User user = trainee.getUser();
        user.setActive(!user.isActive());
        log.info("Trainee {} is now {}", username, user.isActive() ? "active" : "inactive");
        return user.isActive();
    }

    @Transactional
    public void delete(String username, String password) {
        Trainee trainee = authenticate(username, password);
        traineeDao.delete(trainee);
        log.info("Deleted trainee profile {} with all trainings", username);
    }

    @Transactional(readOnly = true)
    public List<Training> getTrainings(String username, String password, LocalDate fromDate,
                                       LocalDate toDate, String trainerName, String trainingType) {
        Validation.requireValidPeriod(fromDate, toDate);
        authenticate(username, password);
        log.debug("Searching trainings of trainee {} from {} to {}", username, fromDate, toDate);
        return trainingDao.findByTrainee(username, fromDate, toDate,
                Validation.blankToNull(trainerName), Validation.blankToNull(trainingType));
    }

    @Transactional(readOnly = true)
    public List<Trainer> getUnassignedTrainers(String username, String password) {
        authenticate(username, password);
        return trainerDao.findActiveNotAssignedToTrainee(username);
    }

    @Transactional
    public Set<Trainer> updateTrainers(String username, String password, List<String> trainerUsernames) {
        Validation.requireNotNull(trainerUsernames, "Trainers list");
        Trainee trainee = authenticate(username, password);

        Set<String> unique = new HashSet<>(trainerUsernames);
        List<Trainer> trainers = unique.isEmpty() ? List.of() : trainerDao.findAllByUsernames(unique);
        if (trainers.size() != unique.size()) {
            throw new IllegalArgumentException("One or more trainers were not found");
        }

        trainee.getTrainers().clear();
        trainee.getTrainers().addAll(trainers);
        log.info("Updated trainers list of trainee {}: {} trainers", username, trainers.size());
        return trainee.getTrainers();
    }
}
