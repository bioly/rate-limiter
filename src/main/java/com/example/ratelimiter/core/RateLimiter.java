package com.example.ratelimiter.core;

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
        this.strategy = strategy;
        this.clock = clock;
    }

    /** Decides one request for the client identified by {@code key}. */
    public Decision tryAcquire(String key) {
        // Time is read here, once, and handed to the strategy. One reading per decision
        // means the strategy can never see two different "nows" while deciding.
        return strategy.tryAcquire(key, clock.nanoTime());
    }
}
