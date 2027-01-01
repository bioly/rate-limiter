package com.example.ratelimiter.core;

import java.time.Duration;
import java.util.Objects;

/**
 * Token bucket algorithm: each client has a bucket holding up to {@code capacity} tokens;
 * each allowed request takes one token (spec R1, R2).
 *
 * <p>Built up test by test, so it is deliberately incomplete:
 * <ul>
 *   <li>one bucket for all keys: separate buckets per key arrive with task006;</li>
 *   <li>no refill yet: tokens return over time in task004;</li>
 *   <li>retry-after is a placeholder: computed in task005;</li>
 *   <li>not thread-safe yet: task007.</li>
 * </ul>
 */
public class TokenBucketStrategy implements RateLimitStrategy {

    private final RateLimit limit;

    // A new bucket starts *full* (spec R1 counter-example): a client that has never been seen
    // may use its whole capacity at once. That burst allowance is the defining trait of a
    // token bucket, compared with a strictly paced "leaky bucket".
    private long tokens;

    public TokenBucketStrategy(RateLimit limit) {
        this.limit = Objects.requireNonNull(limit, "limit must not be null");
        this.tokens = limit.capacity();
    }

    @Override
    public Decision tryAcquire(String key, long nowNanos) {
        // "At least one whole token" (spec R1/R2). Written as >= 1 rather than > 0 on purpose:
        // once refill makes tokens fractional (task004), 0.5 tokens must still mean "rejected".
        if (tokens >= 1) {
            tokens--;
            return Decision.allowed(tokens);
        }
        // Rejection does not touch the bucket: rejected requests are free (spec R5).
        return Decision.rejected(Duration.ZERO); // placeholder until task005
    }
}
