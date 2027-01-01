# Task 002: Configuration & input validation

- **Spec:** [rate-limiter](../specs/rate-limiter.md)
- **Tech stack:** [tech-stack.md](../tech-stack.md)
- **Rules:** R9 Refuse invalid configuration, R4 counter-example (missing key)
- **Depends on:** task001
- **Status:** done

## Goal
Refuse invalid configuration when the limiter is created, and refuse requests that have no client key.

## Scope
- In: validation of capacity, period, strategy at creation; validation of the key on each request.
- Out: behaviour of valid requests.

## Acceptance (spec examples → tests)
| Capacity | Period | Strategy | Outcome |
|---|---|---|---|
| 0 or less | 1 min | token bucket | Refused |
| 10 | 0 or less | token bucket | Refused |
| 10 | 1 min | missing | Refused |
| 1 | 1 s | token bucket | Valid (exactly 1 request per second) |

- R4 Counter-example: a request with a missing key is refused as invalid input and is not counted against any shared "unknown" client.

## Notes
The "exactly 1 request per second" half of the valid row is verified in task003 and task004.

Design decisions made while implementing:
- Capacity and period live in a `RateLimit` record that validates itself in its compact constructor, so an invalid limit cannot exist. The token bucket strategy (task003) takes a `RateLimit`.
- Missing strategy, clock or period → `NullPointerException` (programming error, JDK convention). Bad capacity/period values → `IllegalArgumentException`.
- A null **or blank** key → `IllegalArgumentException` (invalid client input; HTTP maps it to 400 in task008). The strategy is never called for it.

## Progress
- **Completed:** 2027-01-01

| # | Acceptance item | Red | Green |
|---|---|---|---|
| 1 | R9: capacity 0 or less refused | [x] | [x] |
| 2 | R9: period 0 or less refused | [x] | [x] |
| 3 | R9: missing strategy refused | [x] | [x] |
| 4 | R9: capacity 1 / 1s accepted | [x] | [x] |
| 5 | R4: missing key refused, not counted | [x] | [x] |
