/**
 * Spring Boot edge: binds configuration, creates the {@code core} limiter as a bean,
 * and exposes it over HTTP for manual testing with curl.
 *
 * <p>Dependencies point one way only: {@code web -> core}, never the reverse.
 */
package com.example.ratelimiter.web;
