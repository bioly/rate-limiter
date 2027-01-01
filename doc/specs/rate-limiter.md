# Rate Limiter: Specification

**Scope:** In-memory Java library, thread-safe within one JVM. The algorithm is a pluggable strategy chosen when the limiter is created; version 1 ships a **token bucket** with continuous refill. Clients are identified by a string key, and every key gets the same configured limit (**capacity N per period P**, which refills at a rate of N/P).

**Out of scope for version 1:** state shared across several instances, different limits per key, and cleanup of inactive keys. State for every key stays in memory; this is a known limitation.

---

### Rule 1: Must allow a request when the client has at least one whole token
- Example: The one where a client with a 10/min limit makes its 3rd request in quick succession and it is allowed.
- Counter-example: The one where a key the limiter has never seen starts with a full bucket, so its first request is allowed.

### Rule 2: Must reject a request when the client has less than one whole token

Limit 10/min, no time passing between requests:

| Requests already allowed | Outcome of next request |
|---|---|
| 9 | Allowed (10th, last token) |
| 10 | Rejected |

### Rule 3: Should refill tokens continuously as time passes, never beyond capacity

Limit 10/min, so 1 token returns every 6s:

| Tokens before | Time elapsed | Tokens after | Next request |
|---|---|---|---|
| 0 | 6s | 1 | Allowed |
| 0 | 3s | 0.5 | Rejected (part of a token is not enough) |
| 4 | 10 min | 10 (capped) | Allowed |

### Rule 4: Must track each client key independently, with the same limit for all
- Example: The one where client A has used all its tokens and is rejected, while client B's next request is still allowed.
- Counter-example: The one where a request with a missing key is refused as invalid input, rather than being counted against a shared "unknown" client.

### Rule 5: Must not use up capacity for rejected requests
- Example: The one where a client with no tokens sends 50 rejected requests over 6s, and its next request is still allowed because the refill was not reduced.

### Rule 6: Must return the decision, the remaining whole tokens, and the wait before a retry can succeed

Limit 10/min:

| Tokens before request | Decision | Remaining | Retry-after |
|---|---|---|---|
| 10 | Allowed | 9 | 0 |
| 1 | Allowed | 0 | 0 |
| 0.5 | Rejected | 0 | 3s |

### Rule 7: Must never allow more requests than the available tokens when requests arrive at the same time
- Example: The one where a client with 1 token left sends 10 requests at the same moment from different threads, and exactly 1 is allowed.
- Counter-example: The one where simultaneous requests for different keys do not block each other, and each is decided on its own key's tokens.

### Rule 8: Must use the algorithm strategy supplied when the limiter is created
- Example: The one where a limiter created with the token-bucket strategy behaves as described in Rules 1–3.
- Example: The one where a limiter created with a custom strategy (e.g. "allow everything") uses that strategy's decisions, and the limiter itself needs no changes.
- Counter-example: The one where using a different algorithm means creating a new limiter. An existing limiter keeps its strategy and its per-key state.

### Rule 9: Must refuse an invalid configuration when the limiter is created

| Capacity | Period | Strategy | Outcome |
|---|---|---|---|
| 0 or less | 1 min | token bucket | Refused |
| 10 | 0 or less | token bucket | Refused |
| 10 | 1 min | missing | Refused |
| 1 | 1 s | token bucket | Valid (exactly 1 request per second) |

### Rule 10: Should measure time with a replaceable, monotonic clock
- Example: The one where a test moves a fake clock forward 6s, and exactly one token becomes available without any real waiting.
- Counter-example: The one where the clock has not moved between two requests, so no tokens are refilled.
