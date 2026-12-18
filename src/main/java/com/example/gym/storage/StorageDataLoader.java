package com.example.gym.storage;

import com.example.gym.model.Trainee;
import com.example.gym.model.Trainer;
import com.example.gym.model.Training;
import com.example.gym.model.TrainingType;
import com.example.gym.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class StorageDataLoader {
    private static final Logger log = LoggerFactory.getLogger(StorageDataLoader.class);

    public Map<Long, Trainee> loadTrainees(Resource file) {
        Map<Long, Trainee> result = new ConcurrentHashMap<>();
        for (String[] p : readLines(file, "TRAINEE")) {
            Trainee trainee = new Trainee();
            trainee.setUserId(Long.parseLong(p[1]));
            fillUser(trainee, p);
            trainee.setDateOfBirth(LocalDate.parse(p[7]));
            trainee.setAddress(p[8]);
            result.put(trainee.getUserId(), trainee);
        }
        log.info("Loaded {} trainees", result.size());
        return result;
    }

    public Map<Long, Trainer> loadTrainers(Resource file) {
        Map<Long, Trainer> result = new ConcurrentHashMap<>();
        for (String[] p : readLines(file, "TRAINER")) {
            Trainer trainer = new Trainer();
            trainer.setUserId(Long.parseLong(p[1]));
            fillUser(trainer, p);
            trainer.setSpecialization(new TrainingType(p[7]));
            result.put(trainer.getUserId(), trainer);
        }
        log.info("Loaded {} trainers", result.size());
        return result;
    }

    public Map<Long, Training> loadTrainings(Resource file) {
        Map<Long, Training> result = new ConcurrentHashMap<>();
        for (String[] p : readLines(file, "TRAINING")) {
            Training training = new Training();
            training.setId(Long.parseLong(p[1]));
            training.setTraineeId(Long.parseLong(p[2]));
            training.setTrainerId(Long.parseLong(p[3]));
            training.setName(p[4]);
            training.setType(new TrainingType(p[5]));
            training.setDate(LocalDate.parse(p[6]));
            training.setDuration(Integer.parseInt(p[7]));
            result.put(training.getId(), training);
        }
        log.info("Loaded {} trainings", result.size());
        return result;
    }

    private void fillUser(User user, String[] p) {
        user.setFirstName(p[2]);
        user.setLastName(p[3]);
        user.setUsername(p[4]);
        user.setPassword(p[5]);
        user.setActive(Boolean.parseBoolean(p[6]));
    }

    private List<String[]> readLines(Resource file, String type) {
        try (var reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            return reader.lines()
                    .map(line -> line.split(","))
                    .filter(parts -> parts[0].equals(type))
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read data file", e);
        }
    }
}
