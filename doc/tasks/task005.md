# Task 005: Decision details: remaining & retry-after

- **Spec:** [rate-limiter](../specs/rate-limiter.md)
- **Tech stack:** [tech-stack.md](../tech-stack.md)
- **Rules:** R6 Decision, remaining, retry-after
- **Depends on:** task004
- **Status:** todo

## Goal
Fill in the decision result: remaining = whole tokens left after the decision; retry-after = 0 when allowed, or the time until one whole token is available when rejected.

## Acceptance (spec examples → tests)
Limit 10/min:

| Tokens before request | Decision | Remaining | Retry-after |
|---|---|---|---|
| 10 | Allowed | 9 | 0 |
| 1 | Allowed | 0 | 0 |
| 0.5 | Rejected | 0 | 3s |

## Notes
Retry-after when rejected = (1 − current tokens) / refill rate.

## Progress
- **Completed:** –

| # | Acceptance item | Red | Green |
|---|---|---|---|
| 1 | R6: 10 tokens → allowed, remaining 9, retry 0 | [ ] | [ ] |
| 2 | R6: 1 token → allowed, remaining 0, retry 0 | [ ] | [ ] |
| 3 | R6: 0.5 token → rejected, remaining 0, retry 3s | [ ] | [ ] |
