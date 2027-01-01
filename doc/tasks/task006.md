# Task 006: Per-key state isolation

- **Spec:** [rate-limiter](../specs/rate-limiter.md)
- **Tech stack:** [tech-stack.md](../tech-stack.md)
- **Rules:** R4 Independent per-key tracking, shared limit
- **Depends on:** task003
- **Status:** todo

## Goal
Keep a separate bucket for each client key, with every key using the same configured limit.

## Acceptance (spec examples → tests)
- R4 Example: client A has used all its tokens and is rejected, while client B's next request is still allowed.
- Every key gets the same capacity and period (no overrides per key).

## Notes
Per-key state is never evicted (cleanup is out of scope for version 1; see task009).

## Progress
- **Completed:** –

| # | Acceptance item | Red | Green |
|---|---|---|---|
| 1 | R4: A exhausted and rejected, B allowed | [ ] | [ ] |
| 2 | R4: all keys share the same limit | [ ] | [ ] |
