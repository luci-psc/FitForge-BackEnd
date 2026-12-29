# FitForge-BackEnd

Spring Boot 4.1.2 REST backend for a fitness app: people (coaches and individual users), workouts
made of exercises, and coach→client workout assignments. Java 26 toolchain, Gradle, PostgreSQL —
Neon in the cloud, `postgres:16-alpine` in compose.

## Architecture rules — do not "fix" these

Each has been decided deliberately and proposed for "correction" before. The reasoning lives in the
linked memory note.

- **Layered, not hexagonal.** `business` importing `persistence.interfaces` is intentional; an
  ArchUnit "business must not depend on persistence" rule would fail by design. →
  `[[fitforge-layering]]`
- **No Spring Data.** Repositories are hand-written over `EntityManager` + JPQL. Never extend
  `JpaRepository`. JPA/Hibernate itself stays. → `[[no-spring-data-repositories]]`
- **Changing state → JPA. Answering a question → jOOQ** read models, never domain aggregates. Do
  not build a speculative jOOQ layer, and do not rewrite the existing repositories in jOOQ. →
  `[[jpa-writes-jooq-reads]]`
- **`Person` is the only people aggregate root.** `Coach` and `IndividualUser` are *rich* role
  classes with real behaviour — never reduce them to markers or data holders. "Client" is not a
  role: it is an `IndividualUser` with `coachId != null`. A new kind of person costs a domain class,
  a table and one `PersonRoleFactory` component — never a new repository, service or controller. →
  `[[person-aggregate-with-roles]]`
- **One `Dockerfile`**, at the root, for both compose and CI. → `[[single-dockerfile]]`
- Naming: interface `Foo`, implementation `FooImpl`; the impls are package-private.

## Layout

`com.fitforge.`

- `domain/people` (`Person`, `Coach`, `IndividualUser`, `PersonRole`), `domain/workouts`
  (`Workout`, `Exercise`, `WorkoutAssignment`)
- `business` — service interfaces + impls, `PersonRoleFactory` and its implementations;
  `business/dto/{create,retrieve,update}`, `business/mapper` (DTO↔domain)
- `persistence` — `*Entity` classes at the package root; `interfaces` (repository interfaces, domain
  types only), `impl` (package-private `*RepositoryImpl`), `mapper` (entity↔domain), `readmodel`
- `controller`, `configuration` (`GlobalExceptionHandler`), `enums`, `exceptions`

`persistence.jooq` is **generated** into `build/generated-src/jooq` by `jooqCodegen`, which replays
`src/main/resources/db/migration/*.sql` into an in-memory H2. Not source-controlled, excluded from
Sonar, never hand-edited.

## Commands

| | |
|---|---|
| `.\gradlew.bat test` | runs the suite; **Docker must be running** (Testcontainers 2.x) |
| `.\gradlew.bat compileJava` | triggers `jooqCodegen` first |
| `.\gradlew.bat clean test jacocoTestReport sonar` | full quality pass |
| `docker compose up -d` | app + db |
| `docker compose --profile sonar up -d` | adds local SonarQube on :9000 |

`.env` must carry `FITFORGE_DB_URL`, `FITFORGE_DB_USER`, `FITFORGE_DB_PASSWORD` —
`application.properties` has no defaults, so the app will not boot without all three.

## Use Graphify before grep

The code graph answers structural questions in one call instead of a sweep over 70 Java files.

- `graphify_find` — where a symbol is defined · `graphify_callers` — who calls it ·
  `graphify_impact` — blast radius · `graphify_tests_for` — a symbol's tests ·
  `graphify_file_neighbors` — a file's dependencies and dependents · `query_graph` — "how does X
  work" / "where is this behaviour handled"
- Keep Grep and Read for literal strings, config values, migrations and generated code. The graph
  indexes structure, not string constants.
- **Check freshness.** Every result carries `commitSha`. If it does not match `git rev-parse HEAD`,
  read the current file for anything in the diff between them.
- Record a durable project decision as a memory note plus a line in `MEMORY.md` — not in chat.

## Working agreements

- Propose, then wait. Edits are approved manually.
- Keep comments in build and config files to one or two lines; put the rationale in the reply. →
  `[[terse-comments-in-config]]`
- Explanations are often needed for a teacher: plain language, no code changes unless asked.
- Never commit `.env` or credentials. `.githooks/pre-commit` blocks them by filename and by token
  shape; enable it once per clone with `git config core.hooksPath .githooks`.

## Where the project stands

**Done** — domain model and DTO/entity mapping; `PersonRoleFactory` role registry; hand-written
repositories; jOOQ codegen off the Flyway migrations; `GlobalExceptionHandler`; Docker and compose
(app, db, `sonar` profile); a five-stage GitHub Actions pipeline — build, test, SonarCloud, package,
deploy to staging then production — with every action pinned to a commit SHA; Azure Container Apps
hosting for both environments, merged in PR #11. → `[[azure-deploy-setup]]`

**Next, already decided — JWT auth.** Passwords are stored in **plaintext** and
`PersonServiceImpl.changePassword` compares them with `.equals`. This needs
`spring-boot-starter-security` and hashing first. The acting person's id must come from the token:
`WorkoutController.update` takes no actor at all, and `create` / `assign` / `assignCoach` take it as
a request parameter, so ownership is spoofable today. The ownership rules land with that work — a
person edits only workouts they authored, a coach touches only their own clients' assignments. No
migration is needed; roles derive from row presence. → `[[person-aggregate-with-roles]]`
