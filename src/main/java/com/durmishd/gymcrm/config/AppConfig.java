package com.durmishd.gymcrm.config;

import com.durmishd.gymcrm.model.Trainee;
import com.durmishd.gymcrm.model.Trainer;
import com.durmishd.gymcrm.model.Training;
import com.durmishd.gymcrm.storage.StorageNames;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import org.flywaydb.core.Flyway;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;
import org.springframework.core.env.Environment;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Application configuration class.
 * For Maps of Trainers, Trainees and Trainings, we use ConcurrentHashMap to ensure thread safety in a multi-threaded environment.
 */
@Configuration
@ComponentScan(basePackages = "com.durmishd.gymcrm")
@PropertySource("classpath:application.properties")
@EnableTransactionManagement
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

    @Bean
    public DataSource dataSource(@Value("${gymcrm.db.url}") String url,
                                 @Value("${gymcrm.db.username}") String username,
                                 @Value("${gymcrm.db.password}") String password) {
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(url);
        dataSource.setUsername(username);
        dataSource.setPassword(password);
        return dataSource;
    }

    @Bean(initMethod = "migrate")
    public Flyway flyway(DataSource dataSource) {
        return Flyway.configure()
                .dataSource(dataSource)
                .load();
    }

    @Bean
    @DependsOn("flyway")
    public LocalContainerEntityManagerFactoryBean entityManagerFactory(DataSource dataSource, Environment env) {
        LocalContainerEntityManagerFactoryBean emf = new LocalContainerEntityManagerFactoryBean();
        emf.setJpaVendorAdapter(new HibernateJpaVendorAdapter());
        emf.setDataSource(dataSource);
        emf.setPackagesToScan("com.durmishd.gymcrm.model");
        emf.getJpaPropertyMap().put("hibernate.hbm2ddl.auto",
                env.getProperty("hibernate.hbm2ddl.auto", "validate"));
        emf.getJpaPropertyMap().put("hibernate.show_sql",
                env.getProperty("hibernate.show_sql", "false"));
        return emf;
    }

    @Bean
    public PlatformTransactionManager transactionManager(EntityManagerFactory emf) {
        return new JpaTransactionManager(emf);
    }
}
