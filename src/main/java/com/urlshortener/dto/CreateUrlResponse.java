package com.urlshortener.dto;

import java.time.Instant;

public record CreateUrlResponse(
    String shortUrl,
    String shortCode,
    String originalUrl,
    Instant expirationTime
) {}