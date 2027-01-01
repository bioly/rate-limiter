package com.example.ratelimiter.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Token bucket: each client starts with a full bucket, each allowed request takes one token.
 *
 * <p>Task: {@code doc/tasks/task003.md}. Spec: rate-limiter R1, R2.
 *
 * <p>We test through {@link RateLimiter}, the public entry point, rather than calling the
 * strategy directly: that is how real callers use it, and it keeps the tests valid even if
 * the strategy's internals are reshaped later.
 */
class TokenBucketStrategyTest {

    private static final RateLimit TEN_PER_MINUTE = new RateLimit(10, Duration.ofMinutes(1));

    private FakeClock clock;
    private RateLimiter limiter;

    // @BeforeEach runs before *every* test method, so each test gets a fresh clock and
    // fresh buckets. Tests never share state, so they pass in any order.
    @BeforeEach
    void setUp() {
        clock = new FakeClock();
        limiter = new RateLimiter(new TokenBucketStrategy(TEN_PER_MINUTE), clock);
    }

    // --- R1: allow while at least one whole token -------------------------------------------

    @Test
    void the_one_where_an_unseen_key_starts_with_a_full_bucket() {
        assertThat(limiter.tryAcquire("alice").allowed()).isTrue();
    }

    @Test
    void the_one_where_the_3rd_quick_request_under_10_per_minute_is_allowed() {
        allowRequests(2);

        assertThat(limiter.tryAcquire("alice").allowed()).isTrue();
    }

    // --- R2: reject when less than one whole token ------------------------------------------

    // @CsvSource mirrors the spec table row by row, so spec and test can be read side by side.
    // The pair 9 -> allowed / 10 -> rejected pins the boundary from both sides: together they
    // catch an off-by-one in either direction ("<" vs "<=").
    @ParameterizedTest(name = "after {0} allowed requests, the next is allowed={1}")
    @CsvSource({
            "9,  true",   // 10th request takes the last token
            "10, false",  // bucket empty, no time has passed
    })
    void the_one_where_the_bucket_runs_out_at_capacity(int alreadyAllowed, boolean nextAllowed) {
        allowRequests(alreadyAllowed);

        assertThat(limiter.tryAcquire("alice").allowed()).isEqualTo(nextAllowed);
    }

    // A small helper keeps each test to "arrange, act, assert". It also double-checks
    // its own setup: if a setup request were rejected, the test would be lying to us.
    private void allowRequests(int count) {
        for (int i = 0; i < count; i++) {
            assertThat(limiter.tryAcquire("alice").allowed())
                    .as("setup request %d should be allowed", i + 1)
                    .isTrue();
        }
    }
}
