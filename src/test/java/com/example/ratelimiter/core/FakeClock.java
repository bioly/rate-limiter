package com.example.ratelimiter.core;

import java.time.Duration;

/**
 * A {@link MonotonicClock} that only moves when a test calls {@link #advance(Duration)}.
 *
 * <p>Lives in test sources on purpose: production code should never be able to fake time.
 * This is a hand-written "fake" (a simple working implementation), which is usually clearer
 * than a Mockito mock when the behaviour is this small.
 */
public final class FakeClock implements MonotonicClock {

    // Start away from zero so no test can accidentally rely on "time == 0".
    private long nanos = Duration.ofHours(1).toNanos();

    @Override
    public long nanoTime() {
        return nanos;
    }

    /** Moves time forward. Negative durations are refused: a monotonic clock never goes back. */
    public void advance(Duration duration) {
        if (duration.isNegative()) {
            throw new IllegalArgumentException("A monotonic clock cannot go backwards: " + duration);
        }
        nanos += duration.toNanos();
    }
}
