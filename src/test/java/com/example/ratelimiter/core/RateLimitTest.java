package com.example.ratelimiter.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * A limit (capacity N per period P) refuses invalid values when it is created.
 *
 * <p>Task: {@code doc/tasks/task002.md}. Spec: rate-limiter R9.
 */
class RateLimitTest {

    private static final Duration ONE_MINUTE = Duration.ofMinutes(1);

    @Test
    void the_one_where_a_limit_of_1_per_second_is_valid() {
        RateLimit limit = new RateLimit(1, Duration.ofSeconds(1));

        assertThat(limit.capacity()).isEqualTo(1);
        assertThat(limit.period()).isEqualTo(Duration.ofSeconds(1));
    }

    // A parameterized test turns a row of the spec table into one test case per value.
    // We pick the boundary (0), the first value past it (-1) and an extreme (Long.MIN_VALUE):
    // those are where off-by-one and overflow bugs hide. Values like -5 would add nothing.
    @ParameterizedTest(name = "capacity {0} is refused")
    @ValueSource(longs = {0, -1, Long.MIN_VALUE})
    void the_one_where_a_capacity_of_0_or_less_is_refused(long capacity) {
        assertThatThrownBy(() -> new RateLimit(capacity, ONE_MINUTE))
                .isInstanceOf(IllegalArgumentException.class)
                // Asserting on the message keeps it useful: whoever misconfigures the
                // limiter should see which value was wrong, not just "invalid".
                .hasMessageContaining("capacity")
                .hasMessageContaining(String.valueOf(capacity));
    }

    // Duration is not a compile-time constant, so @ValueSource can't hold it directly.
    // Strings parsed with Duration.parse (ISO-8601: PT0S = zero, PT-1S = minus one second) do the job.
    @ParameterizedTest(name = "period {0} is refused")
    @ValueSource(strings = {"PT0S", "PT-1S", "PT-0.000000001S"})
    void the_one_where_a_period_of_0_or_less_is_refused(String isoPeriod) {
        Duration period = Duration.parse(isoPeriod);

        assertThatThrownBy(() -> new RateLimit(10, period))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("period");
    }

    @Test
    void the_one_where_a_missing_period_is_refused() {
        // JDK convention: a null argument is a NullPointerException (see Objects.requireNonNull),
        // a present-but-wrong value is an IllegalArgumentException.
        assertThatThrownBy(() -> new RateLimit(10, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("period");
    }
}
