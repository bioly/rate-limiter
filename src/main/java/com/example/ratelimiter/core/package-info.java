/**
 * The rate limiter itself, in pure Java: limiter, pluggable strategy, decision and clock.
 *
 * <p>This package must not import Spring (enforced by {@code CoreIsFrameworkFreeTest}).
 * Keeping the framework out makes the core fast to unit-test and reusable outside Spring.
 * See doc/tech-stack.md, "core first, framework at the edge".
 */
package com.example.ratelimiter.core;
