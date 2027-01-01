# Task 009: Usage docs & known limitations

- **Spec:** [rate-limiter](../specs/rate-limiter.md)
- **Tech stack:** [tech-stack.md](../tech-stack.md)
- **Rules:** Scope & out-of-scope section
- **Depends on:** task008
- **Status:** todo

## Goal
Expand the project `README.md` (a basic version exists since task001) and update its Status section, so it explains how to build, run and try out the limiter, how to plug in a custom strategy, and what version 1 does not do.

## Acceptance
- Build/run/test commands (from the tech stack).
- Library usage example: create a token-bucket limiter, make a request, read the decision.
- Custom strategy example (ties to R8).
- curl walkthrough showing 200 → 429 → 200 after waiting.
- Known limitations listed: single JVM only; one shared limit for all keys; per-key state never evicted.

## Progress
- **Completed:** –

| # | Acceptance item | Red | Green |
|---|---|---|---|
| 1 | Build/run/test commands documented | [ ] | [ ] |
| 2 | Library usage example documented | [ ] | [ ] |
| 3 | Custom strategy example documented | [ ] | [ ] |
| 4 | curl walkthrough documented | [ ] | [ ] |
| 5 | Known limitations listed | [ ] | [ ] |
