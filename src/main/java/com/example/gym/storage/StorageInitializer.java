package com.example.gym.storage;

import com.example.gym.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Map;
import java.util.function.Consumer;

@Component
public class StorageInitializer implements BeanPostProcessor {
    private static final Logger log = LoggerFactory.getLogger(StorageInitializer.class);
    private Resource dataFile;

    @Value("${storage.data.file}")
    public void setDataFile(Resource dataFile) {
        this.dataFile = dataFile;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Object postProcessAfterInitialization(Object bean, String beanName) {
        switch (beanName) {
            case "traineeStorage" -> load("TRAINEE", p -> addTrainee((Map<Long, Trainee>) bean, p));
            case "trainerStorage" -> load("TRAINER", p -> addTrainer((Map<Long, Trainer>) bean, p));
            case "trainingStorage" -> load("TRAINING", p -> addTraining((Map<Long, Training>) bean, p));
            default -> { }
        }
        return bean;
    }

    private void load(String type, Consumer<String[]> action) {
        try (var reader = new BufferedReader(
                new InputStreamReader(dataFile.getInputStream(), StandardCharsets.UTF_8))) {
            reader.lines()
                    .map(line -> line.split(","))
                    .filter(parts -> parts[0].equals(type))
                    .forEach(action);
            log.info("Loaded {} data", type);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read data file", e);
        }
    }

    private void addTrainee(Map<Long, Trainee> map, String[] p) {
        Trainee t = new Trainee();
        t.setUserId(Long.parseLong(p[1]));
        fillUser(t, p);
        t.setDateOfBirth(LocalDate.parse(p[7]));
        t.setAddress(p[8]);
        map.put(t.getUserId(), t);
    }

    private void addTrainer(Map<Long, Trainer> map, String[] p) {
        Trainer t = new Trainer();
        t.setUserId(Long.parseLong(p[1]));
        fillUser(t, p);
        t.setSpecialization(new TrainingType(p[7]));
        map.put(t.getUserId(), t);
    }

    private void addTraining(Map<Long, Training> map, String[] p) {
        Training t = new Training();
        t.setId(Long.parseLong(p[1]));
        t.setTraineeId(Long.parseLong(p[2]));
        t.setTrainerId(Long.parseLong(p[3]));
        t.setName(p[4]);
        t.setType(new TrainingType(p[5]));
        t.setDate(LocalDate.parse(p[6]));
        t.setDuration(Integer.parseInt(p[7]));
        map.put(t.getId(), t);
    }

    private void fillUser(User user, String[] p) {
        user.setFirstName(p[2]);
        user.setLastName(p[3]);
        user.setUsername(p[4]);
        user.setPassword(p[5]);
        user.setActive(Boolean.parseBoolean(p[6]));
    }
}