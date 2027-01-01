# Task 007: Concurrency safety

- **Spec:** [rate-limiter](../specs/rate-limiter.md)
- **Tech stack:** [tech-stack.md](../tech-stack.md)
- **Rules:** R7 No over-admission under concurrency
- **Depends on:** task006
- **Status:** todo

## Goal
Make "check and take a token" atomic for each key, so that simultaneous requests from many threads never allow more requests than there are tokens, and different keys don't block each other.

## Acceptance (spec examples → tests)
- R7 Example: a client with 1 token left sends 10 requests at the same moment from different threads, and exactly 1 is allowed.
- R7 Counter-example: simultaneous requests for different keys do not block each other, and each is decided on its own key's tokens.
- Stress check: N threads × M requests against one key; total allowed ≤ capacity + refill over the elapsed (fake) time.

## Notes
Scope is a single JVM only. Creating a key's bucket for the first time must also be race-free (two threads seeing a new key at once get the same bucket).

## Progress
- **Completed:** –

| # | Acceptance item | Red | Green |
|---|---|---|---|
| 1 | R7: 1 token, 10 simultaneous → exactly 1 allowed | [ ] | [ ] |
| 2 | R7: different keys don't block each other | [ ] | [ ] |
| 3 | R7: stress, allowed ≤ capacity + refill | [ ] | [ ] |
| 4 | R7: first-time bucket creation is race-free | [ ] | [ ] |
