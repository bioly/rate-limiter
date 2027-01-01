# Task 004: Token bucket: continuous refill with cap

- **Spec:** [rate-limiter](../specs/rate-limiter.md)
- **Tech stack:** [tech-stack.md](../tech-stack.md)
- **Rules:** R3 Continuous refill, capped at capacity, R10 Replaceable, monotonic clock, R5 Rejected requests consume nothing (moved from task003)
- **Depends on:** task003
- **Status:** done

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
- **Completed:** 2027-01-01

| # | Acceptance item | Red | Green |
|---|---|---|---|
| 1 | R3: 0 tokens + 6s → allowed | [x] | [x] |
| 2 | R3: 0 tokens + 3s → rejected | [x] | [x] |
| 3 | R3: 4 tokens + 10 min → capped at 10 | [x] | [x] |
| 4 | R10: fake clock +6s → exactly one token | [x] | [x] |
| 5 | R10: clock not moved → no refill | [x] | [x] |
| 6 | R5: 50 rejections over 6s, next allowed | [x] | [x] |
| 7 | R9: 1/1s allows exactly one per second | [x] | [x] |
| 8 | Extra (R3): exactly one interval gives exactly one token (1 per 21s, floating point) | [x] | [x] |

## Notes (implementation)
- All items share one mechanism (lazy refill), so their tests were written together. Items 1, 3, 4, 6 and 7 failed against the code without refill. Items 2 and 5 already passed, so their red was shown with deliberate bugs: `tokens > 0` failed item 2, and refilling from the absolute clock reading failed item 5. Making a rejection cost a token failed item 6.
- Item 8 was added because a deliberate bug survived: computing the rate first (`elapsed * (capacity / period)`) passes every 10/min example, but with 1 per 21s it yields 0.9999999999999999 tokens after exactly 21s. The new test catches it.
- Tokens are now a `double`; whole tokens are reported as `remaining` (rounded down).
