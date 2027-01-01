package com.example.ratelimiter.core;

import java.time.Duration;

/**
 * The outcome of one request: allowed or rejected, how many whole requests remain,
 * and how long to wait before a retry could succeed (spec R6).
 *
 * <p>A record is a good fit: a decision is an immutable value, so we get
 * constructor, accessors, equals/hashCode and toString with no boilerplate.
 */
public record Decision(boolean allowed, long remaining, Duration retryAfter) {

    // Named factory methods read better at the call site than a raw constructor:
    // Decision.allowed(9) says what it means; new Decision(true, 9, Duration.ZERO) does not.

    /** An allowed request: no waiting needed. */
    public static Decision allowed(long remaining) {
        return new Decision(true, remaining, Duration.ZERO);
    }

    /** A rejected request: nothing remains, and the caller should wait {@code retryAfter}. */
    public static Decision rejected(Duration retryAfter) {
        return new Decision(false, 0, retryAfter);
    }
}
