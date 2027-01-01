package com.example.ratelimiter.core;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.time.Duration;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The limiter delegates every decision to the strategy it was created with.
 *
 * <p>Task: {@code doc/tasks/task001.md}. Spec: rate-limiter R8, R10.
 */
class RateLimiterTest {

    // A clock that never moves. Enough for tests that don't care about time;
    // the lambda works because MonotonicClock has a single abstract method.
    private static final MonotonicClock FROZEN_CLOCK = () -> 0L;

    // --- R8: strategy supplied at construction -------------------------------------------

    @Test
    void the_one_where_a_custom_allow_everything_strategy_decides() {
        // The strategy is a functional interface, so a custom algorithm can be a one-line lambda.
        // That is the whole point of the Strategy pattern: new behaviour, zero changes to RateLimiter.
        RateLimitStrategy allowEverything = (key, nowNanos) -> Decision.allowed(Long.MAX_VALUE);
        RateLimiter limiter = new RateLimiter(allowEverything, FROZEN_CLOCK);

        for (int i = 0; i < 1_000; i++) {
            assertThat(limiter.tryAcquire("alice").allowed()).isTrue();
        }
    }

    @Test
    void the_one_where_the_limiter_returns_the_strategys_decision_unchanged() {
        Decision rejection = Decision.rejected(Duration.ofSeconds(5));
        RateLimiter limiter = new RateLimiter((key, nowNanos) -> rejection, FROZEN_CLOCK);

        // Records get value-based equals() for free, so we can compare whole decisions
        // instead of checking allowed/remaining/retryAfter one field at a time.
        assertThat(limiter.tryAcquire("alice")).isEqualTo(rejection);
    }

    @Test
    void the_one_where_the_strategy_receives_the_callers_key() {
        RateLimitStrategy onlyBob = (key, nowNanos) ->
                key.equals("bob") ? Decision.allowed(0) : Decision.rejected(Duration.ofSeconds(1));
        RateLimiter limiter = new RateLimiter(onlyBob, FROZEN_CLOCK);

        assertThat(limiter.tryAcquire("bob").allowed()).isTrue();
        assertThat(limiter.tryAcquire("alice").allowed()).isFalse();
    }

    @Test
    void the_one_where_the_strategy_cannot_be_swapped_on_a_live_limiter() {
        // Reflection lets a test pin down a *design* rule, not just behaviour:
        // final fields mean nothing can replace the strategy or clock after construction...
        assertThat(RateLimiter.class.getDeclaredFields())
                .isNotEmpty()
                .allMatch(field -> Modifier.isFinal(field.getModifiers()), "is final");

        // ...and the only public operation is deciding a request: no setStrategy(), no swap().
        assertThat(Arrays.stream(RateLimiter.class.getDeclaredMethods())
                .filter(method -> Modifier.isPublic(method.getModifiers()))
                .map(Method::getName))
                .containsExactly("tryAcquire");
    }

    @Test
    void the_one_where_the_limiter_keeps_its_strategy_and_its_state_for_its_whole_life() {
        // A stateful strategy: allows the first two requests, rejects the rest.
        // If the limiter ever swapped or re-created the strategy, the count would reset.
        RateLimitStrategy allowTwo = new RateLimitStrategy() {
            private int used;

            @Override
            public Decision tryAcquire(String key, long nowNanos) {
                return ++used <= 2 ? Decision.allowed(2 - used) : Decision.rejected(Duration.ofSeconds(1));
            }
        };
        RateLimiter limiter = new RateLimiter(allowTwo, FROZEN_CLOCK);

        // Creating another limiter with a different algorithm is how you "switch" (spec R8)...
        new RateLimiter((key, nowNanos) -> Decision.allowed(Long.MAX_VALUE), FROZEN_CLOCK);

        // ...and it leaves the existing limiter, with its strategy and state, untouched.
        assertThat(limiter.tryAcquire("alice").allowed()).isTrue();
        assertThat(limiter.tryAcquire("alice").allowed()).isTrue();
        assertThat(limiter.tryAcquire("alice").allowed()).isFalse();
    }

    // --- R10: replaceable, monotonic clock ------------------------------------------------

    @Test
    void the_one_where_the_fake_clock_advances_without_real_waiting() {
        FakeClock clock = new FakeClock();
        long start = clock.nanoTime();

        // Time only moves when the test says so: reading twice gives the same value.
        assertThat(clock.nanoTime()).isEqualTo(start);

        clock.advance(Duration.ofSeconds(6));

        // "6 seconds later" in zero real seconds. This is what keeps refill tests fast and
        // deterministic; Thread.sleep() would make them slow and flaky on a busy CI machine.
        assertThat(clock.nanoTime() - start).isEqualTo(Duration.ofSeconds(6).toNanos());
    }

    @Test
    void the_one_where_the_strategy_sees_the_time_of_the_limiters_clock() {
        FakeClock clock = new FakeClock();
        // A one-element array is a common trick to let a lambda write to a local "variable":
        // lambdas may only capture effectively-final locals, but the array's contents can change.
        long[] seenNanos = new long[1];
        RateLimiter limiter = new RateLimiter((key, nowNanos) -> {
            seenNanos[0] = nowNanos;
            return Decision.allowed(0);
        }, clock);

        clock.advance(Duration.ofSeconds(6));
        limiter.tryAcquire("alice");

        assertThat(seenNanos[0]).isEqualTo(clock.nanoTime());
    }

    @Test
    void the_one_where_the_system_clock_never_goes_backwards() {
        MonotonicClock system = MonotonicClock.system();

        long first = system.nanoTime();
        long second = system.nanoTime();

        assertThat(second).isGreaterThanOrEqualTo(first);
    }
}
