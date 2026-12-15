package com.durmishd.gymcrm;

import com.durmishd.gymcrm.config.AppConfig;
import com.durmishd.gymcrm.storage.StorageInitializer;
import com.durmishd.gymcrm.storage.StorageNames;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.util.Map;

public class Main {
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        try (var context = new AnnotationConfigApplicationContext(AppConfig.class)) {
            Map<?, ?> trainees = context.getBean(StorageNames.TRAINEES, Map.class);
            log.info("Trainees loaded: {}", trainees.values());
        }
    }
}
