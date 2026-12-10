
package com.urlshortener.service;

import com.urlshortener.dto.*;
import com.urlshortener.repository.UrlRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.time.Instant;

@Service
public class UrlWriteService {

    private final GlobalCounterService counterService;
    private final ShortCodeGenerator generator;
    private final UrlRepository repository;
    private final UrlCacheService cacheService;

    @Value("${app.base-url}")
    private String baseUrl;

    public UrlWriteService(
        GlobalCounterService counterService,
        ShortCodeGenerator generator,
        UrlRepository repository,
        UrlCacheService cacheService
    ) {
        this.counterService = counterService;
        this.generator = generator;
        this.repository = repository;
        this.cacheService = cacheService;
    }

    public CreateUrlResponse create(CreateUrlRequest request) {

        validateUrl(request.originalUrl());

        Instant now = Instant.now();
        Instant expiry = request.expirationTime();

        if (expiry != null && !expiry.isAfter(now)) {
            throw new IllegalArgumentException(
                "Expiration must be in the future"
            );
        }

        String alias = request.alias();

        // Custom alias provided by the user
        if (alias != null && !alias.isBlank()) {

            validateAlias(alias);

            // Check whether alias already exists
            if (repository.existsByShortCode(alias)) {
                throw new IllegalArgumentException(
                    "Alias already exists: " + alias
                );
            }

            long id = counterService.getNextId();

            boolean inserted = repository.insert(
                id,
                alias,
                request.originalUrl(),
                expiry
            );

            // Database uniqueness constraint handles concurrent requests
            if (!inserted) {
                throw new IllegalArgumentException(
                    "Alias already exists: " + alias
                );
            }

            try {
                cacheService.put(
                    alias,
                    request.originalUrl(),
                    expiry
                );
            } catch (Exception ignored) {
                // Redis failure does not invalidate database write.
            }

            return new CreateUrlResponse(
                baseUrl + "/" + alias,
                alias,
                request.originalUrl(),
                expiry
            );
        }

        // No alias provided: generate a short code
        for (int attempt = 0; attempt < 10; attempt++) {

            long id = counterService.getNextId();

            String code = generator.generate(
                request.originalUrl(), id
            );

            boolean inserted = repository.insert(
                id,
                code,
                request.originalUrl(),
                expiry
            );

            if (!inserted) {
                continue;
            }

            try {
                cacheService.put(
                    code,
                    request.originalUrl(),
                    expiry
                );
            } catch (Exception ignored) {
                // Redis failure does not invalidate database write.
            }

            return new CreateUrlResponse(
                baseUrl + "/" + code,
                code,
                request.originalUrl(),
                expiry
            );
        }

        throw new IllegalStateException(
            "Unable to generate unique short code"
        );
    }

    private void validateAlias(String alias) {

        if (!alias.matches("[a-zA-Z0-9_-]{3,50}")) {
            throw new IllegalArgumentException(
                "Alias must contain 3-50 alphanumeric characters, hyphens or underscores"
            );
        }
    }

    private void validateUrl(String value) {
        try {
            URI uri = URI.create(value);

            if (uri.getHost() == null ||
                !("http".equalsIgnoreCase(uri.getScheme()) ||
                  "https".equalsIgnoreCase(uri.getScheme()))) {
                throw new IllegalArgumentException("Invalid URL");
            }

        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid URL");
        }
    }
}
