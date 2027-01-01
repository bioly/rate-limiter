# Task 008: HTTP demo endpoint (curl)

- **Spec:** [rate-limiter](../specs/rate-limiter.md): exposes R1, R2, R4, R6, R9 over HTTP
- **Tech stack:** [tech-stack.md § HTTP demo contract](../tech-stack.md#http-demo-contract-task008)
- **Rules:** R1, R2, R4, R6, R9 (HTTP mapping only; the behaviour itself is delivered by task001–task007)
- **Depends on:** task007
- **Status:** todo

## Goal
Wire the core limiter into Spring Boot and expose it at `GET /api/resource`, so it can be tried out with `curl`.

## Scope
- In: `@ConfigurationProperties` for capacity/period, a `RateLimiter` bean with the token-bucket strategy and system clock, a controller that maps `Decision` to status code and headers.
- Out: a servlet filter or interceptor that limits every endpoint, auth, and limits per endpoint.

## Acceptance (HTTP mapping → MockMvc tests)
| Request | Limiter state | Status | Headers |
|---|---|---|---|
| `X-Client-Id: alice` | tokens left | 200 | `X-RateLimit-Remaining: <n>` |
| `X-Client-Id: alice` | no whole token | 429 | `Retry-After: <ceil seconds>`, `X-RateLimit-Remaining: 0` |
| no `X-Client-Id` | – | 400 | – |

- R4 over HTTP: `alice` exhausted → 429 while `bob` → 200.
- R9 over HTTP: invalid `rate-limiter.capacity` / `period` makes application startup fail.
- Manual: the curl walkthrough in [tech-stack.md](../tech-stack.md) behaves as described against `./mvnw spring-boot:run`.

## Notes
- `Retry-After` carries whole seconds, so round **up**: 2.1s → `3`. Rounding down would invite a retry that is still rejected.
- Tests replace the clock bean with the fake clock, so 429 → 200 transitions need no sleeping.

## Progress
- **Completed:** –

| # | Acceptance item | Red | Green |
|---|---|---|---|
| 1 | Tokens left → 200 + X-RateLimit-Remaining | [ ] | [ ] |
| 2 | Exhausted → 429 + Retry-After (ceil) + Remaining 0 | [ ] | [ ] |
| 3 | Missing X-Client-Id → 400 | [ ] | [ ] |
| 4 | R4: alice 429 while bob 200 | [ ] | [ ] |
| 5 | R9: invalid config fails startup | [ ] | [ ] |
| 6 | Manual curl walkthrough works | [ ] | [ ] |
