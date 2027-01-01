package com.example.ratelimiter.core;

/**
 * A source of monotonic time for the limiter (spec R10).
 *
 * <p>Named {@code MonotonicClock} rather than {@code Clock} to avoid clashing with
 * {@link java.time.Clock}, which is a wall clock, and wall clocks can jump backwards
 * (NTP corrections, manual changes). A rate limiter only needs <em>elapsed</em> time,
 * which is exactly what a monotonic clock guarantees.
 */
@FunctionalInterface
public interface MonotonicClock {

    /** Current reading in nanoseconds. Only differences between readings are meaningful. */
    long nanoTime();

    /** The real clock, backed by {@link System#nanoTime()}. */
    static MonotonicClock system() {
        // A method reference is enough: System::nanoTime already matches "() -> long",
        // so no implementing class is needed. System.nanoTime() is monotonic by contract,
        // unlike System.currentTimeMillis().
        return System::nanoTime;
    }
}
