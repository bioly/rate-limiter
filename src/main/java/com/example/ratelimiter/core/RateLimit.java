package com.example.ratelimiter.core;

import java.time.Duration;
import java.util.Objects;

/**
 * A rate limit: at most {@code capacity} requests per {@code period} (spec R9).
 *
 * <p>Validation lives in the value itself, so an invalid limit cannot exist at all:
 * every strategy that receives a {@code RateLimit} can trust it without re-checking.
 * ("Make illegal states unrepresentable.")
 */
public record RateLimit(long capacity, Duration period) {

    // A *compact* constructor: no parameter list and no field assignments. It runs before
    // the record's fields are set, which makes it the natural place for validation.
    public RateLimit {
        Objects.requireNonNull(period, "period must not be null");
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be positive, was " + capacity);
        }
        // Duration.isPositive() is false for zero *and* negative durations: one check covers both.
        if (!period.isPositive()) {
            throw new IllegalArgumentException("period must be positive, was " + period);
        }
    }
}
