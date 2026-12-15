package com.urlshortener.service;

import com.urlshortener.dto.CreateUrlRequest;
import com.urlshortener.dto.CreateUrlResponse;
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
    @Value("${app.base-url}") private String baseUrl;

    public UrlWriteService(GlobalCounterService counterService, ShortCodeGenerator generator,
            UrlRepository repository, UrlCacheService cacheService) {
        this.counterService = counterService; this.generator = generator;
        this.repository = repository; this.cacheService = cacheService;
    }

    public CreateUrlResponse create(CreateUrlRequest request) {
        validateUrl(request.originalUrl());
        Instant expiry = request.expirationTime();
        if (expiry != null && !expiry.isAfter(Instant.now()))
            throw new IllegalArgumentException("Expiration must be in the future");

        String alias = request.alias();
        if (alias != null && !alias.isBlank()) {
            validateAlias(alias);
            long id = counterService.getNextId();
            if (!repository.insert(id, alias, request.originalUrl(), expiry))
                throw new IllegalArgumentException("Alias already exists: " + alias);
            cache(alias, request.originalUrl(), expiry);
            return response(alias, request.originalUrl(), expiry);
        }

        for (int attempt = 0; attempt < 10; attempt++) {
            long id = counterService.getNextId();
            String code = generator.generate(request.originalUrl(), id);
            if (repository.insert(id, code, request.originalUrl(), expiry)) {
                cache(code, request.originalUrl(), expiry);
                return response(code, request.originalUrl(), expiry);
            }
        }
        throw new IllegalStateException("Unable to generate unique short code");
    }

    private CreateUrlResponse response(String code, String original, Instant expiry) {
        return new CreateUrlResponse(baseUrl + "/" + code, code, original, expiry);
    }
    private void cache(String code, String original, Instant expiry) {
        try { cacheService.put(code, original, expiry); } catch (Exception ignored) { }
    }
    private void validateAlias(String alias) {
        if (!alias.matches("[a-zA-Z0-9_-]{3,50}"))
            throw new IllegalArgumentException("Alias must contain 3-50 alphanumeric characters, hyphens or underscores");
    }
    private void validateUrl(String value) {
        try {
            URI uri = URI.create(value);
            if (uri.getHost() == null || !("http".equalsIgnoreCase(uri.getScheme())
                    || "https".equalsIgnoreCase(uri.getScheme())))
                throw new IllegalArgumentException();
        } catch (IllegalArgumentException e) { throw new IllegalArgumentException("Invalid URL"); }
    }
}
