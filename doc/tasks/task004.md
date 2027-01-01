# Task 004: Token bucket: continuous refill with cap

- **Spec:** [rate-limiter](../specs/rate-limiter.md)
- **Tech stack:** [tech-stack.md](../tech-stack.md)
- **Rules:** R3 Continuous refill, capped at capacity, R10 Replaceable, monotonic clock, R5 (time-based example)
- **Depends on:** task003
- **Status:** todo

## Goal
Refill tokens continuously, in proportion to time elapsed on the injected clock (rate = capacity / period), never going above capacity.

## Scope
- In: tokens stored as fractional amounts, refill calculated lazily on each request, cap at capacity.
- Out: background timers, and the retry-after value (task005).

## Acceptance (spec examples → tests)
Limit 10/min, so 1 token returns every 6s:

| Tokens before | Time elapsed | Tokens after | Next request |
|---|---|---|---|
| 0 | 6s | 1 | Allowed |
| 0 | 3s | 0.5 | Rejected (part of a token is not enough) |
| 4 | 10 min | 10 (capped) | Allowed |

- R10 Example: advancing the fake clock by 6s makes exactly one token available without real waiting.
- R10 Counter-example: if the clock has not moved between two requests, no tokens are refilled.
- R5 Example: a client with no tokens sends 50 rejected requests over 6s, and its next request is still allowed.
- R9 valid row: capacity 1 / 1s allows exactly one request per second.

## Progress
- **Completed:** –

| # | Acceptance item | Red | Green |
|---|---|---|---|
| 1 | R3: 0 tokens + 6s → allowed | [ ] | [ ] |
| 2 | R3: 0 tokens + 3s → rejected | [ ] | [ ] |
| 3 | R3: 4 tokens + 10 min → capped at 10 | [ ] | [ ] |
| 4 | R10: fake clock +6s → exactly one token | [ ] | [ ] |
| 5 | R10: clock not moved → no refill | [ ] | [ ] |
| 6 | R5: 50 rejections over 6s, next allowed | [ ] | [ ] |
| 7 | R9: 1/1s allows exactly one per second | [ ] | [ ] |
