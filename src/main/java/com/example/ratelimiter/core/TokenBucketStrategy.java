package com.example.ratelimiter.core;

import java.time.Duration;
import java.util.Objects;

/**
 * Token bucket algorithm: each client has a bucket holding up to {@code capacity} tokens;
 * each allowed request takes one token, and tokens flow back continuously at
 * {@code capacity / period} (spec R1, R2, R3).
 *
 * <p>Built up test by test, so it is deliberately incomplete:
 * <ul>
 *   <li>one bucket for all keys: separate buckets per key arrive with task006;</li>
 *   <li>retry-after is a placeholder: computed in task005;</li>
 *   <li>not thread-safe yet: task007.</li>
 * </ul>
 */
public class TokenBucketStrategy implements RateLimitStrategy {

    private final RateLimit limit;
    private final long periodNanos;

    // A new bucket starts *full* (spec R1 counter-example): a client that has never been seen
    // may use its whole capacity at once. That burst allowance is the defining trait of a
    // token bucket, compared with a strictly paced "leaky bucket".
    //
    // double, not long: continuous refill produces fractions (3 s at 10/min = 0.5 tokens),
    // and throwing those fractions away would make the client lose time on every request.
    private double tokens;

    // When the bucket was last brought up to date. There is no background timer: tokens are
    // topped up *lazily*, when a request arrives, from the time elapsed since the last one.
    // Idle clients therefore cost zero CPU.
    private long lastRefillNanos;
    private boolean started;

    public TokenBucketStrategy(RateLimit limit) {
        this.limit = Objects.requireNonNull(limit, "limit must not be null");
        this.periodNanos = limit.period().toNanos();
        this.tokens = limit.capacity();
    }

    @Override
    public Decision tryAcquire(String key, long nowNanos) {
        refill(nowNanos);

        // "At least one whole token" (spec R1/R2): 0.5 tokens is still a rejection.
        if (tokens >= 1) {
            tokens--;
            // The caller sees whole requests only: 2.7 tokens means 2 more requests can pass.
            return Decision.allowed((long) Math.floor(tokens));
        }
        // Rejection does not touch the bucket: rejected requests are free (spec R5).
        return Decision.rejected(Duration.ZERO); // placeholder until task005
    }

    private void refill(long nowNanos) {
        // The monotonic clock has no meaningful zero (System.nanoTime() can even be negative),
        // so the first request only sets the starting point. The bucket is already full.
        if (!started) {
            lastRefillNanos = nowNanos;
            started = true;
            return;
        }
        // Only *differences* between monotonic readings mean anything (see MonotonicClock).
        long elapsedNanos = nowNanos - lastRefillNanos;
        lastRefillNanos = nowNanos;

        // Multiply before dividing: elapsed * capacity / period. Computing a rate first
        // (capacity / period, a tiny inexact fraction of a token per ns) and then multiplying
        // compounds two rounding errors: with 1 per 21 s, exactly 21 s yields 0.9999999999999999
        // tokens and the request is wrongly rejected. Pinned by a test in TokenBucketStrategyTest.
        double refilled = (double) elapsedNanos * limit.capacity() / periodNanos;

        // Math.min caps the bucket at capacity (spec R3): idle time cannot be saved up
        // beyond one full burst.
        tokens = Math.min(limit.capacity(), tokens + refilled);
    }
}
