# Implementation Tasks

Tasks are numbered globally (`task000.md`, `task001.md`, …) across all specs.
Technology choices, commands and code conventions: [tech-stack.md](../tech-stack.md).
Each task names the spec it implements and the rules it covers, so every rule
can be traced to the task that delivers it.

## Conventions
- **One spec, many tasks.** A task belongs to exactly one spec (or is marked as an enabler).
- **Numbering continues.** A new spec's tasks start after the highest existing number; numbers are never reused.
- **Rule references** use `<spec>#R<n>` plus the rule title, e.g. `rate-limiter#R3 Continuous refill`.
- **Acceptance = spec examples.** Each example or table row listed under a task becomes at least one automated test.
- **Status** is one of:
  - `todo`: not started.
  - `in-progress`: at least one acceptance item has a test written (red).
  - `done`: every acceptance item is green and the full suite passes.

## TDD workflow (red → green)
Each acceptance item in a task's **Progress** section is delivered in two steps:
1. **Red:** write the test for that item, run it, and see it fail for the expected reason. Tick `red`.
2. **Green:** write the minimum production code to make it pass, with the whole suite green. Tick `green`.

No production code is written without a failing test first. Work one item at a time.

## Tracking progress
- Tick checkboxes in the task file as soon as each step happens.
- When the first item goes red, set the task's `Status` to `in-progress`, here and in the task file.
- When the last item goes green, set `Status` to `done` in both places and fill in `Completed` with the date.
- The Task list below is the single overview of what is done and what is not.

## Specs
| Spec | Tasks |
|---|---|
| [rate-limiter](../specs/rate-limiter.md) | task000–task009 |

## Task list
| Task | Title | Spec | Rules | Depends on | Status |
|---|---|---|---|---|---|
| [task000](task000.md) | Project scaffold | rate-limiter (enabler) | – | – | done |
| [task001](task001.md) | Core contract: limiter, strategy, decision, clock | rate-limiter | R8, R10 | task000 | done |
| [task002](task002.md) | Configuration & input validation | rate-limiter | R9, R4 (missing key) | task001 | done |
| [task003](task003.md) | Token bucket: consume and reject | rate-limiter | R1, R2 | task002 | done |
| [task004](task004.md) | Token bucket: continuous refill with cap | rate-limiter | R3, R5, R10 | task003 | todo |
| [task005](task005.md) | Decision details: remaining & retry-after | rate-limiter | R6 | task004 | todo |
| [task006](task006.md) | Per-key state isolation | rate-limiter | R4 | task003 | todo |
| [task007](task007.md) | Concurrency safety | rate-limiter | R7 | task006 | todo |
| [task008](task008.md) | HTTP demo endpoint (curl) | rate-limiter | R1, R2, R4, R6, R9 over HTTP | task007 | todo |
| [task009](task009.md) | Usage docs & known limitations | rate-limiter | Scope / out-of-scope | task008 | todo |

## Traceability: rate-limiter
| Rule | Title | Delivered by | Exposed over HTTP |
|---|---|---|---|
| R1 | Allow while at least one whole token | task003 | task008 |
| R2 | Reject when less than one whole token | task003 | task008 |
| R3 | Continuous refill, capped at capacity | task004 | – |
| R4 | Independent per-key tracking, shared limit | task006, task002 (missing key) | task008 |
| R5 | Rejected requests consume nothing | task004 (observable only with refill) | – |
| R6 | Decision, remaining, retry-after | task005 | task008 |
| R7 | No over-admission under concurrency | task007 | – |
| R8 | Strategy supplied at construction | task001 | – |
| R9 | Refuse invalid configuration | task002 | task008 |
| R10 | Replaceable, monotonic clock | task001, task004 | – |
