# Task 003: Token bucket: consume and reject

- **Spec:** [rate-limiter](../specs/rate-limiter.md)
- **Tech stack:** [tech-stack.md](../tech-stack.md)
- **Rules:** R1 Allow while at least one whole token, R2 Reject when less than one whole token, R5 Rejected requests consume nothing
- **Depends on:** task002
- **Status:** todo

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

- R5 Example: 50 rejected requests leave the bucket state unchanged (full scenario with elapsed time is completed in task004).

## Progress
- **Completed:** –

| # | Acceptance item | Red | Green |
|---|---|---|---|
| 1 | R1: 3rd quick request under 10/min allowed | [ ] | [ ] |
| 2 | R1: unseen key starts full, first request allowed | [ ] | [ ] |
| 3 | R2: 10th request (last token) allowed | [ ] | [ ] |
| 4 | R2: 11th request rejected | [ ] | [ ] |
| 5 | R5: rejected requests leave state unchanged | [ ] | [ ] |
