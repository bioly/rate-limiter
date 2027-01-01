# Task 003: Token bucket: consume and reject

- **Spec:** [rate-limiter](../specs/rate-limiter.md)
- **Tech stack:** [tech-stack.md](../tech-stack.md)
- **Rules:** R1 Allow while at least one whole token, R2 Reject when less than one whole token (R5 moved to task004)
- **Depends on:** task002
- **Status:** done

## Goal
Implement the token bucket strategy without refill: buckets start full, each allowed request takes one token, and a request is rejected when less than one whole token is left.

## Scope
- In: `TokenBucketStrategy` built from a `RateLimit` (task002), bucket created full on first sight of a key, consumption, rejection, rejections that don't change state.
- Out: refill over time (task004), remaining/retry-after values (task005), concurrency (task007).

## Acceptance (spec examples → tests)
- R1 Example: a client with a 10/min limit makes its 3rd quick request and it is allowed.
- R1 Counter-example: a key the limiter has never seen starts with a full bucket, so its first request is allowed.
- R2 (limit 10/min, no time passing):

| Requests already allowed | Outcome of next request |
|---|---|
| 9 | Allowed (10th, last token) |
| 10 | Rejected |

- R5 Example: moved to task004. Without refill, a bucket that wrongly goes negative on rejections behaves exactly like one that stays at 0 (both reject), so the rule is only observable once tokens return over time. The code already leaves the bucket untouched on rejection.

## Progress
- **Completed:** 2027-01-01

| # | Acceptance item | Red | Green |
|---|---|---|---|
| 1 | R1: 3rd quick request under 10/min allowed | [x] | [x] |
| 2 | R1: unseen key starts full, first request allowed | [x] | [x] |
| 3 | R2: 10th request (last token) allowed | [x] | [x] |
| 4 | R2: 11th request rejected | [x] | [x] |
| 5 | R5: rejected requests leave state unchanged → moved to task004 | – | – |

## Notes
- Items 1 and 3 passed against the "allow everything" first version, so they had no natural red. Their red was shown with deliberate bugs instead: `tokens > 1` (off by one) failed item 3; a bucket starting with 2 tokens failed item 1.
- Deliberate gaps, each driven by a later task's failing test: one bucket for all keys (task006), no refill (task004), retry-after placeholder (task005), not thread-safe (task007).
