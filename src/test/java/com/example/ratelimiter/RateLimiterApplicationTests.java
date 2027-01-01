package com.example.ratelimiter;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Smoke test: the Spring application context starts.
 *
 * <p>Task: {@code doc/tasks/task000.md}, item 2.
 */
// @SpringBootTest looks for the @SpringBootApplication class in this package (or above)
// and boots the full context, without starting a real HTTP server (webEnvironment = MOCK).
@SpringBootTest
class RateLimiterApplicationTests {

    // An empty body is intentional: if any bean fails to be created or wired,
    // the context fails to start and this test fails before it even runs.
    @Test
    void context_loads() {
    }
}
