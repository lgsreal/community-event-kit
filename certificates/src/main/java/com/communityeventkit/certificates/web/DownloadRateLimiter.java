package com.communityeventkit.certificates.web;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Simple per-key fixed-window rate limiter for the unauthenticated certificate
 * download. In a multi-node deployment this should be backed by a shared store;
 * for the single-instance portal it provides basic brute-force protection.
 */
@ApplicationScoped
public class DownloadRateLimiter {

    private final ConcurrentHashMap<String, Bucket> buckets = new ConcurrentHashMap<>();

    @ConfigProperty(name = "cek.portal.rate-limit.requests-per-minute", defaultValue = "30")
    int requestsPerMinute;

    @ConfigProperty(name = "cek.portal.rate-limit.window-minutes", defaultValue = "1")
    int windowMinutes;

    private int maxRequests;
    private long windowMillis;

    @PostConstruct
    void init() {
        this.maxRequests = Math.max(requestsPerMinute, 1);
        this.windowMillis = Math.max(windowMinutes, 1) * 60_000L;
    }

    /** Returns true when the key is still within its request budget. */
    public boolean allow(String key) {
        if (key == null || key.isBlank()) {
            return false;
        }
        Instant now = Instant.now();
        Instant windowEnd = now.plusMillis(windowMillis);
        Bucket bucket = buckets.compute(key, (k, existing) -> {
            if (existing == null || now.isAfter(existing.expiry)) {
                return new Bucket(windowEnd, 1);
            }
            existing.count++;
            return existing;
        });
        return bucket.count <= maxRequests;
    }

    /** Resets all tracked limits; intended for tests. */
    public void clear() {
        buckets.clear();
    }

    private static class Bucket {
        final Instant expiry;
        int count;

        Bucket(Instant expiry, int count) {
            this.expiry = expiry;
            this.count = count;
        }
    }
}
