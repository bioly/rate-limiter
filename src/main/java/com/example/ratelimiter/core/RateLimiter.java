package com.example.ratelimiter.core;

import java.util.Objects;

/**
 * Entry point of the library: asks the configured strategy whether a client's request may pass.
 *
 * <p>This is the <em>context</em> of the Strategy pattern: it knows nothing about any
 * particular algorithm, so adding one never requires a change here (spec R8).
 */
public class RateLimiter {

    private final RateLimitStrategy strategy;
    private final MonotonicClock clock;

    public RateLimiter(RateLimitStrategy strategy, MonotonicClock clock) {
        // requireNonNull returns its argument, so check and assignment fit on one line.
        // Validating here (fail fast) means a misconfigured limiter never gets created.
        this.strategy = Objects.requireNonNull(strategy, "strategy must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    /** Decides one request for the client identified by {@code key}. */
    public Decision tryAcquire(String key) {
        // Guard clause first: invalid input is rejected before the strategy sees it,
        // so a bad request can never create or drain a bucket (spec R4 counter-example).
        // isBlank() also catches "" and whitespace-only keys.
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("key must not be null or blank");
        }

        // Time is read here, once, and handed to the strategy. One reading per decision
        // means the strategy can never see two different "nows" while deciding.
        return strategy.tryAcquire(key, clock.nanoTime());
    }
}
