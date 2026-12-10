package com.urlshortener.service;

import com.urlshortener.repository.UrlRepository;
import com.urlshortener.exception.*;

import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class UrlReadService {

    private final UrlRepository repository;
    private final UrlCacheService cacheService;

    public UrlReadService(
        UrlRepository repository,
        UrlCacheService cacheService
    ) {
        this.repository = repository;
        this.cacheService = cacheService;
    }

    public String resolve(String code) {

        try {
            var cached = cacheService.get(code);

            if (cached.isPresent()) {
                return cached.get();
            }
        } catch (Exception ignored) {
            // Fall back to database.
        }

        var mapping = repository.findByShortCode(code)
            .orElseThrow(() ->
                new UrlNotFoundException("Short URL not found"));

        if (mapping.expiresAt() != null &&
            !mapping.expiresAt().isAfter(Instant.now())) {

            try {
                cacheService.evict(code);
            } catch (Exception ignored) {
            }

            throw new UrlExpiredException("Short URL expired");
        }

        try {
            cacheService.put(
                code,
                mapping.originalUrl(),
                mapping.expiresAt()
            );
        } catch (Exception ignored) {
        }

        return mapping.originalUrl();
    }
}