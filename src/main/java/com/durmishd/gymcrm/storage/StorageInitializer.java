package com.durmishd.gymcrm.storage;

import com.durmishd.gymcrm.model.Trainee;
import com.durmishd.gymcrm.model.Trainer;
import com.durmishd.gymcrm.model.Training;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

@Component
public class StorageInitializer implements BeanPostProcessor {
    private static final Logger log = LoggerFactory.getLogger(StorageInitializer.class);
    private Resource dataFile;

    @Value("${storage.init.file}")
    public void setDataFile(Resource dataFile) {
        this.dataFile = dataFile;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Object postProcessAfterInitialization(Object bean, String beanName) {
        switch (beanName) {
            case StorageNames.TRAINEES -> load((Map<Long, Trainee>) bean, "TRAINEE;", EntityLineParser::toTrainee, Trainee::getUserId);
            case StorageNames.TRAINERS -> load((Map<Long, Trainer>) bean, "TRAINER;", EntityLineParser::toTrainer, Trainer::getUserId);
            case StorageNames.TRAININGS -> load((Map<Long, Training>) bean, "TRAINING;", EntityLineParser::toTraining, Training::getTrainingId);
            default -> { } // everything else is ignored
        }
        return bean;
    }

    private List<String[]> readDataFile(String prefix) {
        try (var reader = new BufferedReader(new InputStreamReader(dataFile.getInputStream(), StandardCharsets.UTF_8))) {
            return reader.lines()
                    .filter(line -> line.startsWith(prefix))
                    .map(line -> line.split(";", -1))
                    .toList();
        } catch (UncheckedIOException | IOException e) {
            throw new IllegalStateException("Failed to read data file from " + dataFile.getFilename(), e);
        }
    }

    /** Fail-fast, no skipping the malformed rows */
    private <T> void load(Map<Long, T> storage, String prefix, Function<String[], T> parser, Function<T, Long> idOf) {
        String type = prefix.substring(0, prefix.length() - 1);
        var data = readDataFile(prefix);
        log.debug("Loaded {} {} entries from data file {}", data.size(), type, dataFile.getFilename());
        try {
            for (var fields : data) {
                var entity = parser.apply(fields);
                storage.put(idOf.apply(entity), entity);
                log.debug("Loaded {} with id {}", type, idOf.apply(entity));
            }
        } catch (IllegalArgumentException | DateTimeParseException e) {
            throw new IllegalStateException("Failed to parse " + prefix + " from data file " + dataFile.getFilename(), e);
        }
        log.info("Initialized {} storage with {} entries", type, storage.size());
    }
}
