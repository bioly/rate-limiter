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
 * <p>Tasks: {@code doc/tasks/task003.md} (R1, R2), {@code doc/tasks/task004.md} (R3, R5, R10, R9 valid row).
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

    // --- R3: continuous refill, capped at capacity --------------------------------------------
    // 10/min means one token returns every 6 seconds.

    // Durations as ISO-8601 strings again: PT6S = 6 seconds. JUnit converts each CSV column
    // to the parameter type; Duration has a static parse(), which JUnit uses automatically.
    @ParameterizedTest(name = "{0} tokens, then {1} passes: next allowed={2}")
    @CsvSource({
            "0, PT6S, true",   // exactly one token has come back
            "0, PT3S, false",  // half a token is not enough (R2: at least one *whole* token)
    })
    void the_one_where_tokens_come_back_over_time(int tokensBefore, Duration elapsed, boolean nextAllowed) {
        allowRequests(10 - tokensBefore);
        clock.advance(elapsed);

        assertThat(limiter.tryAcquire("alice").allowed()).isEqualTo(nextAllowed);
    }

    @Test
    void the_one_where_a_long_idle_period_refills_only_up_to_capacity() {
        allowRequests(6); // 4 tokens left
        clock.advance(Duration.ofMinutes(10)); // would be +100 tokens without the cap

        // Full again: exactly 10 allowed, and the 11th rejected. Without the cap, an idle client
        // could save up an unlimited burst, defeating the point of a limit.
        allowRequests(10);
        assertThat(limiter.tryAcquire("alice").allowed()).isFalse();
    }

    @Test
    void the_one_where_exactly_one_interval_gives_exactly_one_token_despite_floating_point() {
        // Found by a deliberate bug that first survived the other tests: computing the rate first,
        // elapsed * (1.0 / 21 s), gives 0.9999999999999999 tokens after exactly 21 s, and the
        // request would be rejected. 10/min happens to round cleanly; 1 per 21 s does not.
        RateLimiter onePer21s =
                new RateLimiter(new TokenBucketStrategy(new RateLimit(1, Duration.ofSeconds(21))), clock);
        assertThat(onePer21s.tryAcquire("alice").allowed()).isTrue();

        clock.advance(Duration.ofSeconds(21));

        assertThat(onePer21s.tryAcquire("alice").allowed()).isTrue();
    }

    // --- R10: replaceable, monotonic clock ------------------------------------------------------

    @Test
    void the_one_where_advancing_the_fake_clock_by_6s_makes_exactly_one_token_available() {
        allowRequests(10);
        clock.advance(Duration.ofSeconds(6));

        assertThat(limiter.tryAcquire("alice").allowed()).isTrue();
        assertThat(limiter.tryAcquire("alice").allowed()).isFalse();
    }

    @Test
    void the_one_where_the_clock_has_not_moved_so_nothing_is_refilled() {
        allowRequests(10);

        // No clock.advance() at all. FakeClock starts at 1 hour, not 0, so an implementation
        // that wrongly refills from the *absolute* clock reading (instead of the time elapsed
        // since the last request) would hand out tokens here and fail this test.
        assertThat(limiter.tryAcquire("alice").allowed()).isFalse();
    }

    // --- R5: rejected requests consume nothing ---------------------------------------------------

    @Test
    void the_one_where_50_rejected_requests_over_6s_do_not_delay_the_next_token() {
        allowRequests(10);

        // 50 attempts spread over 6 seconds (120 ms apart), all rejected because no whole
        // token is back yet. If rejections cost tokens, the bucket would be 50 in debt.
        for (int i = 0; i < 50; i++) {
            assertThat(limiter.tryAcquire("alice").allowed()).as("retry %d", i + 1).isFalse();
            clock.advance(Duration.ofMillis(120));
        }

        // 50 x 120 ms = 6 s: exactly one token has refilled, untouched by the retries.
        assertThat(limiter.tryAcquire("alice").allowed()).isTrue();
    }

    // --- R9 valid row: capacity 1 per 1 second ---------------------------------------------------

    @Test
    void the_one_where_a_limit_of_1_per_second_allows_exactly_one_request_per_second() {
        RateLimiter onePerSecond =
                new RateLimiter(new TokenBucketStrategy(new RateLimit(1, Duration.ofSeconds(1))), clock);

        for (int second = 0; second < 3; second++) {
            assertThat(onePerSecond.tryAcquire("alice").allowed()).as("first in second %d", second).isTrue();
            assertThat(onePerSecond.tryAcquire("alice").allowed()).as("second in second %d", second).isFalse();
            clock.advance(Duration.ofSeconds(1));
        }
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
