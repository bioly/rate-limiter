# Tech Stack

Referenced from: [doc index](README.md) · [tasks](tasks/README.md) · [task000 scaffold](tasks/task000.md)

## Summary
| Area | Choice | Why |
|---|---|---|
| Language | **Java 25 (LTS)** | Current LTS, installed locally. Records, sealed types and virtual threads are available. |
| Build | **Maven** with the Maven Wrapper (`./mvnw`) | Installed locally; the wrapper pins the Maven version so any checkout builds the same way. |
| Framework | **Spring Boot 4.2.1** (`spring-boot-starter-webmvc`) | Only for the HTTP demo layer, so the limiter can be tried out with `curl`. |
| Unit tests | **JUnit 5 (Jupiter)** + **AssertJ** | Both come with `spring-boot-starter-webmvc-test` (Boot 4 split the old `starter-test`/`starter-web` into per-technology modules). AssertJ reads like the spec ("is allowed", "has remaining 9"). |
| HTTP tests | **Spring Boot Test** + **MockMvc** | Tests the endpoint without starting a real server. |
| Concurrency tests | JDK only: `ExecutorService`, `CountDownLatch` | Enough to start N threads at the same moment (R7). No extra library needed. |
| Time | `java.time` + our own `Clock` abstraction | Tests advance a fake clock instead of sleeping (R10). |

## Architecture: core first, framework at the edge
```
com.example.ratelimiter
├── core/   ← pure Java: RateLimiter, RateLimitStrategy, Decision, Clock, TokenBucketStrategy
│             NO Spring imports. This is what the spec describes.
└── web/    ← Spring Boot: config properties, controller, HTTP mapping of Decision
```
- The `core` package must compile and be tested **without Spring**. That keeps unit tests fast (milliseconds) and the library reusable.
- Spring only *wires* the core: it creates one `RateLimiter` bean from configuration and exposes it over HTTP.

## HTTP demo contract (task008)
| Aspect | Choice |
|---|---|
| Endpoint | `GET /api/resource` |
| Client key | `X-Client-Id` request header (missing key → `400 Bad Request`, R4) |
| Allowed | `200 OK`, header `X-RateLimit-Remaining` |
| Rejected | `429 Too Many Requests`, headers `Retry-After` (seconds, rounded up) and `X-RateLimit-Remaining: 0` |
| Config | `application.yml`: `rate-limiter.capacity`, `rate-limiter.period` |

Example:
```bash
curl -i -H "X-Client-Id: alice" http://localhost:8080/api/resource
```

## Commands
| Purpose | Command |
|---|---|
| Build and run all tests | `./mvnw verify` |
| Run one test class | `./mvnw test -Dtest=TokenBucketStrategyTest` |
| Start the app | `./mvnw spring-boot:run` |

## Code conventions
- **TDD, red → green.** See the [tasks README](tasks/README.md#tdd-workflow-red--green).
- **Test names follow the spec.** Test methods are named after the "The one where…" example they verify, e.g. `the_one_where_an_unseen_key_starts_with_a_full_bucket()`. Each test class links to its task in its Javadoc.
- **Teaching comments.** Code that is worth learning from (an algorithm step, a concurrency decision, a Spring mechanism, a test technique) gets a short inline comment explaining *why*, not *what*. Obvious code stays uncommented.
- **Immutable values.** Use records (`Decision`, config) where possible.
