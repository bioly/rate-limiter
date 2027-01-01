package com.example.ratelimiter.core;

/**
 * A pluggable rate-limiting algorithm: the <em>Strategy</em> in the Strategy pattern (spec R8).
 *
 * <p>The limiter (the "context") owns <em>when</em> a decision is made and <em>what time</em>
 * it is; the strategy owns <em>how</em> to decide and keeps whatever per-key state its
 * algorithm needs. Token bucket is the first implementation; others can be added
 * without touching {@link RateLimiter}.
 */
// @FunctionalInterface makes the compiler reject a second abstract method,
// which would silently break every lambda-based strategy (as used in the tests).
@FunctionalInterface
public interface RateLimitStrategy {

    /**
     * Decides one request for {@code key}.
     *
     * @param key      the client key
     * @param nowNanos the current reading of a monotonic clock, in nanoseconds. The strategy
     *                 receives time instead of reading it, so it stays deterministic and easy
     *                 to test.
     */
    Decision tryAcquire(String key, long nowNanos);
}
