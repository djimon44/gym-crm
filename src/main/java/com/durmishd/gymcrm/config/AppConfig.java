package com.durmishd.gymcrm.config;

import com.durmishd.gymcrm.model.Trainee;
import com.durmishd.gymcrm.model.Trainer;
import com.durmishd.gymcrm.model.Training;
import com.durmishd.gymcrm.storage.StorageNames;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Application configuration class.
 * For Maps of Trainers, Trainees and Trainings, we use ConcurrentHashMap to ensure thread safety in a multi-threaded environment.
 */
@Configuration
@ComponentScan(basePackages = "com.durmishd.gymcrm")
@PropertySource("classpath:application.properties")
public class AppConfig {

    @Bean(StorageNames.TRAINERS)
    public Map<Long, Trainer> trainersStorage() {
        return new ConcurrentHashMap<>();
    }

    @Bean(StorageNames.TRAINEES)
    public Map<Long, Trainee> traineesStorage() {
        return new ConcurrentHashMap<>();
    }

    @Bean(StorageNames.TRAININGS)
    public Map<Long, Training> trainingsStorage() {
        return new ConcurrentHashMap<>();
    }

    @Bean
    public static PropertySourcesPlaceholderConfigurer propertySourcesPlaceholderConfigurer() {
        return new PropertySourcesPlaceholderConfigurer();
    }
}
