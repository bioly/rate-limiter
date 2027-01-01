# rate-limiter

A simple, in-memory rate limiter in Java with pluggable algorithms (Strategy pattern), plus a small Spring Boot HTTP endpoint for trying it out with `curl`.

Built spec-first and test-first (TDD, red → green), as a learning project: the code carries inline comments explaining *why* at the places worth learning from.

## Status

🚧 Work in progress. Progress is tracked task by task in [doc/tasks](doc/tasks/README.md).

| Available now | Planned |
|---|---|
| Core contract: `RateLimiter`, `RateLimitStrategy`, `Decision`, `MonotonicClock` | Token bucket strategy with continuous refill |
| | Per-client limits, thread safety |
| | HTTP demo endpoint (`GET /api/resource`) |

## How it works (target design)

- Each client is identified by a string key, and every key gets the same limit: **capacity N per period P**.
- Version 1 ships a **token bucket**: each client starts with N tokens, each allowed request takes one, and tokens trickle back at N/P.
- Every request returns a **decision**: allowed or rejected, how many requests remain, and how long to wait before retrying.
- The algorithm is a **strategy** passed in when the limiter is created, so new algorithms need no changes to the limiter.

Full behaviour: [doc/specs/rate-limiter.md](doc/specs/rate-limiter.md).

## Tech stack

Java 25 · Maven (wrapper included) · Spring Boot 4.2.1 · JUnit 5 · AssertJ. Details: [doc/tech-stack.md](doc/tech-stack.md).

## Getting started

Requires JDK 25. No local Maven needed: `./mvnw` downloads the right version.

```bash
./mvnw verify            # build and run all tests
./mvnw spring-boot:run   # start the app on http://localhost:8080
```

## Project layout

```
src/main/java/com/example/ratelimiter/
├── core/   pure Java limiter (no Spring; enforced by a test)
└── web/    Spring Boot wiring and HTTP endpoint
doc/
├── specs/  behaviour specs (Example Mapping)
├── tasks/  implementation tasks mapped to spec rules, with progress
└── tech-stack.md
```
