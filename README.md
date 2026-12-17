# Gym CRM (Spring Core)

In-memory gym CRM module built with plain Spring (no Boot), Java 21, Maven.

## Run
mvn clean verify          # build + tests + coverage report (target/site/jacoco)
Run com.durmishd.gymcrm.Main for an end-to-end demo.

## Structure
config / model / storage / dao / service / facade / util / exceptions

## Design notes
- Storage: one ConcurrentHashMap bean per entity, filled at startup from
  init-data.csv by a BeanPostProcessor; file path set in application.properties.
- Injection: services into GymFacade via constructor; everything else via setters.
- Usernames: First.Last, with a numeric suffix if taken by any trainer or trainee.
- Passwords: 10 random characters from SecureRandom.
- Seed data parsing is fail-fast: a malformed row stops startup.
- Username does not change when a name is updated.

## Known limitations
- Deleting a trainee does not delete their trainings (no cascade in map storage).
- Username generation is not atomic: concurrent creates of the same name could get the same username.
- DAOs return stored instances, so callers can modify state without update().