package com.example.gym.config;

import com.example.gym.model.Trainee;
import com.example.gym.model.Trainer;
import com.example.gym.model.Training;
import com.example.gym.storage.StorageDataLoader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;
import org.springframework.core.io.Resource;

import java.util.Map;

@Configuration
@PropertySource("classpath:application.properties")
public class StorageConfig {

    @Bean
    public static PropertySourcesPlaceholderConfigurer placeholders() {
        return new PropertySourcesPlaceholderConfigurer();
    }

    @Bean
    public Map<Long, Trainee> traineeStorage(StorageDataLoader loader, @Value("${storage.data.file}") Resource dataFile) {
        return loader.loadTrainees(dataFile);
    }

    @Bean
    public Map<Long, Trainer> trainerStorage(StorageDataLoader loader, @Value("${storage.data.file}") Resource dataFile) {
        return loader.loadTrainers(dataFile);
    }

    @Bean
    public Map<Long, Training> trainingStorage(StorageDataLoader loader, @Value("${storage.data.file}") Resource dataFile) {
        return loader.loadTrainings(dataFile);
    }
}
