# Gym CRM

A gym CRM built on plain Spring 7 (no Boot), Hibernate 7 via JPA, and PostgreSQL, with Java 21 and Maven.

## Run

```
docker compose up -d      # PostgreSQL 17 on localhost:5432 (db/user gymcrm, password localdev)
mvn clean verify          # build, all tests, JaCoCo report and the 80% line coverage check
mvn compile exec:java -Dexec.mainClass=com.durmishd.gymcrm.Main   # end-to-end demo
```

The tests do not need Docker. `src/test/resources/application.properties` points the same Spring
configuration at an in-memory H2 database in PostgreSQL mode, and Flyway applies the real migrations
from `src/main/resources/db/migration` to it, so the DAO tests run real queries against the real
schema. Service, facade and util tests are plain Mockito unit tests.

The database password can be overridden with the `DB_PASSWORD` environment variable.
The schema is owned by Flyway; Hibernate only validates it (`hbm2ddl.auto=validate`).

`Main` walks through every feature: it creates a trainer and a trainee, logs in, assigns the trainer,
adds a training, searches trainings, lists unassigned trainers, changes the password,
deactivates and reactivates the trainee, and deletes it.

## Structure

```
auth        Credentials and AuthenticationService (username/password matching)
config      AppConfig: DataSource, Flyway, EntityManagerFactory, transaction manager
criteria    search criteria records for the training searches
dao         JPA data access, one DAO per aggregate
exceptions  EntityNotFoundException, AuthenticationException
facade      GymFacade, the single entry point
model       JPA entities
service     business logic and transaction boundaries
util        username and password generation, validation
```

## Data model

Six tables, created by `V1__create_schema.sql`; `V2__training_types.sql` seeds the training types.

| Table             | Purpose                                                                 |
|-------------------|-------------------------------------------------------------------------|
| `users`           | first name, last name, unique username, password, active flag           |
| `trainee`         | date of birth and address (both optional), unique FK to `users`         |
| `trainer`         | specialization (FK to `training_type`), unique FK to `users`            |
| `training_type`   | fixed list: Fitness, Yoga, Zumba, Stretching, Resistance                |
| `trainee_trainer` | many-to-many link between trainees and trainers                         |
| `training`        | trainee, trainer, type, name, date and duration in minutes              |

Trainee and Trainer each *have* a User (`@OneToOne` on `user_id`); they do not inherit from it.
JPA inheritance with the JOINED strategy would make `trainee.id` the same value as `users.id`, but the
task requires each table to have its own primary key. Composition gives exactly that: `trainee` and
`trainer` have their own identity columns and reference `users` through a unique foreign key.
It also keeps the shared user data (credentials, active flag) in one place that the user-level
operations (password change, activation) can work on without caring about the role.

## Design decisions

**Usernames are the business key; ids stay internal.**
Every operation identifies people by username, which is unique across trainees and trainers
(`users.username` is UNIQUE). Database ids are generated identity values used only for joins
and foreign keys; the facade never takes or returns one as an identifier. A username is generated as
`First.Last`, with a numeric suffix (`First.Last1`, `First.Last2`, ...) if it is already taken, and it
never changes, not even when the person's name is updated.

**Transactions live on the services, read-only by default.**
Each service class is annotated `@Transactional(readOnly = true)`, and only the methods that write
override it with `@Transactional`. A read-only transaction tells Hibernate it can skip dirty checking
and flushing. Updates do not call any save method: the service loads the managed entity, changes it,
and Hibernate's dirty checking writes the changes at commit. DAOs have no transaction annotations;
they always run inside the service's transaction.

**Authentication happens in the facade, and the facade always acts on the authenticated user.**
Every facade method except `createTrainee` and `createTrainer` takes `Credentials`, authenticates them
for the right role first, and only then calls the service, passing `credentials.username()` as the
target. There is no way to pass a different username, so a trainee cannot read, update, delete or
book trainings for anyone else. The authentication failure message is the same for an unknown user and
a wrong password, so it does not reveal which usernames exist.

**Activation is not idempotent, and inactive users can still log in.**
Activating an active user or deactivating an inactive one throws `IllegalStateException`
("User X is already active"), as the task requires. The active flag does not block authentication:
an inactive user can still log in, including to reactivate themselves. The flag does affect
visibility: inactive trainers are not offered in the "unassigned trainers" list.

**Password rules.**
New passwords must be non-blank, at least 10 characters, and different from the current one;
otherwise `IllegalArgumentException`. The checks that need no data run before the user is loaded.
Generated passwords are 10 random characters from `SecureRandom` and always contain an upper-case
letter, a lower-case letter, a digit and a special character.

**Search semantics.**
"Trainer name" in the trainee's training search, and "trainee name" in the trainer's search, match the
person's first name exactly. Training type matches the type name. All criteria are optional and
combined with AND; results are ordered by training date. The search queries fetch the trainee, the
trainer, both users and the training type in the same query, so results can be used after the
transaction has ended. "Trainers not assigned to a trainee" returns active trainers only.

**Cascade delete is defined in both Hibernate and the database.**
Deleting a trainee is a hard delete that also removes its trainings and its trainer links.
In Hibernate, `Trainee.trainings` uses `CascadeType.REMOVE` with `orphanRemoval`, the user is
removed through the `@OneToOne` cascade, and the trainee owns the `trainee_trainer` association, so
Hibernate deletes those rows itself. In the schema, `training.trainee_id` and
`trainee_trainer.trainee_id` are `ON DELETE CASCADE`. The user row is the exception: the foreign key
points from `trainee` to `users`, so the database cannot cascade to it, and only Hibernate removes it.
The two layers do different jobs: Hibernate keeps the persistence context consistent (no deleted
trainings are left behind as managed entities in the same session), while the database guarantees
integrity for any delete, including ones that do not go through the application, such as a manual SQL
script. `TraineeDaoImplTest` verifies the result: trainings, user row and links are gone; the trainer
and its user remain.

**Why Training Type is its own table (task note 14).**
Training types are fixed reference data, not free text typed in per training. Keeping them in a
separate table with a foreign key means:
- no typos or variants ("Yoga", "yoga", "Yoga ") that would split searches and reports;
- one shared list for both `trainer.specialization_id` and `training.training_type_id`;
- the database rejects a training or trainer with a type that does not exist;
- renaming a type, if ever needed, is one row instead of every training.

The entity is `@Immutable`, and the application only ever reads it; the services look up the
managed type by name instead of trusting the object they were given.

## Known limitations

- **Passwords are stored in plain text.** A real system would store a BCrypt (or Argon2) hash and
  compare with the hash function; the comparison already uses `MessageDigest.isEqual` to be
  constant-time.
- **No maximum password length in code.** The `users.password` column is `VARCHAR(100)`, but
  `changePassword` only checks the 10-character minimum. A longer password is rejected by the
  database at flush with a persistence exception instead of a clear `IllegalArgumentException`.
- **Two transactions per facade call.** Authentication runs in its own read-only transaction and the
  service call in a second one, so the user is loaded twice. It is correct and costs one extra query.
  The alternative is `@Transactional` on the facade method, which the service transactions would join
  (default propagation REQUIRED); this design keeps transaction handling in the service layer instead.
- **Username generation is not atomic.** Two concurrent creates for the same name can pick the same
  username; the UNIQUE constraint then rejects the second insert with a persistence exception instead
  of retrying with the next suffix.
