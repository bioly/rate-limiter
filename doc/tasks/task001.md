# Task 001: Core contract: limiter, strategy, decision, clock

- **Spec:** [rate-limiter](../specs/rate-limiter.md)
- **Tech stack:** [tech-stack.md](../tech-stack.md)
- **Rules:** R8 Strategy supplied at construction, R10 Replaceable, monotonic clock
- **Depends on:** task000
- **Status:** done

## Goal
Define the public shape of the library: a limiter that delegates every decision to a strategy supplied at construction, a decision result, and a clock abstraction.

## Scope
- In:
  - Limiter entry point: "try request for key" → decision.
  - Strategy abstraction (the pluggable algorithm), fixed for the limiter's lifetime.
  - Decision result carrying: allowed/rejected, remaining whole tokens, retry-after duration.
  - Clock abstraction with a system (monotonic) implementation and a controllable fake for tests.
- Out: the token bucket algorithm itself, validation rules (task002).

## Acceptance (spec examples → tests)
- R8 Example: a limiter built with a custom "allow everything" strategy returns that strategy's decisions; the limiter needs no changes.
- R8 Counter-example: a different algorithm requires a new limiter; an existing limiter keeps its strategy and per-key state (no setter/swap on the limiter).
- R10 Example (contract part): the fake clock can be advanced by a given duration without real waiting.

## Notes
The token-bucket part of R8's first example ("behaves as Rules 1–3") is verified in task003 and task004.

## Progress
- **Completed:** 2027-01-01

| # | Acceptance item | Red | Green |
|---|---|---|---|
| 1 | R8: custom allow-all strategy decides; limiter unchanged | [x] | [x] |
| 2 | R8: strategy fixed at construction, no swap on a live limiter | [x] | [x] |
| 3 | R10: fake clock advances without real waiting | [x] | [x] |
