# Task 000: Project scaffold

- **Spec:** [rate-limiter](../specs/rate-limiter.md) (enabler, no rule)
- **Tech stack:** [tech-stack.md](../tech-stack.md)
- **Rules:** –
- **Depends on:** –
- **Status:** done

## Goal
Create a buildable Spring Boot project on Java 25 with Maven Wrapper, the `core`/`web` package layout, and a green test suite, so every later task can start with a failing test.

## Scope
- In:
  - Maven project (`pom.xml`) with Spring Boot 4.2.1 parent, `spring-boot-starter-webmvc`, `spring-boot-starter-webmvc-test`; `java.version` = 25.
  - Maven Wrapper (`./mvnw`) committed so the build does not depend on a locally installed Maven.
  - Packages `com.example.ratelimiter.core` (pure Java) and `com.example.ratelimiter.web` (Spring).
  - Spring Boot application class, empty `application.yml`.
  - `.gitignore` for Maven/IDE output.
- Out: any rate-limiting behaviour.

## Acceptance
- `./mvnw verify` passes on Java 25.
- A context-loads smoke test starts the Spring application context.
- A guard test fails the build if any class in `core` imports `org.springframework`.
- `./mvnw spring-boot:run` starts the app on port 8080.

## Notes
The guard test enforces the "core first, framework at the edge" rule from the tech stack without an extra library. Sketch:

```java
@Test
void core_package_does_not_depend_on_spring() throws IOException {
    // We scan *source* files rather than loaded classes: it is simple and needs no
    // bytecode library. Good enough for a guard rail; ArchUnit would be the
    // heavyweight alternative if the rules ever grow.
    Path core = Path.of("src/main/java/com/example/ratelimiter/core");
    try (Stream<Path> files = Files.walk(core)) {
        List<Path> offenders = files
                .filter(p -> p.toString().endsWith(".java"))
                .filter(p -> readUnchecked(p).contains("import org.springframework"))
                .toList();
        // Listing the offenders (not just "false") makes a failure self-explanatory.
        assertThat(offenders).as("core must stay framework-free").isEmpty();
    }
}
```

Red phase in practice: the smoke and guard tests were written first and failed (no `@SpringBootConfiguration` found; `core` directory missing), then went green once the application class and packages existed. Item 4 is a manual check (start the app, port 8080 answers), so its red and green are ticked together.

## Progress
- **Completed:** 2027-01-01

| # | Acceptance item | Red | Green |
|---|---|---|---|
| 1 | ./mvnw verify passes on Java 25 | [x] | [x] |
| 2 | Spring context loads (smoke test) | [x] | [x] |
| 3 | Guard: core has no Spring imports | [x] | [x] |
| 4 | App starts on port 8080 | [x] | [x] |
