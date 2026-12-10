package com.urlshortener.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

@Service
public class UrlCacheService {

    private final StringRedisTemplate redis;

    public UrlCacheService(StringRedisTemplate redis) {
        this.redis = redis;
    }

    public Optional<String> get(String code) {
        return Optional.ofNullable(
            redis.opsForValue().get("url:" + code)
        );
    }

    public void put(
        String code,
        String originalUrl,
        Instant expiry
    ) {
        Duration ttl = Duration.ofHours(1);

        if (expiry != null) {
            Duration remaining =
                Duration.between(Instant.now(), expiry);

            if (remaining.isNegative() || remaining.isZero()) {
                return;
            }

            if (remaining.compareTo(ttl) < 0) {
                ttl = remaining;
            }
        }

        redis.opsForValue().set(
            "url:" + code,
            originalUrl,
            ttl
        );
    }

    public void evict(String code) {
        redis.delete("url:" + code);
    }
}