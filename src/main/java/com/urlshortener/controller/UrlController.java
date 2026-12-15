package com.urlshortener.controller;

import com.urlshortener.dto.CreateUrlRequest;
import com.urlshortener.dto.CreateUrlResponse;
import com.urlshortener.service.UrlReadService;
import com.urlshortener.service.UrlWriteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;

@RestController
public class UrlController {
    private final UrlWriteService writeService;
    private final UrlReadService readService;

    public UrlController(UrlWriteService writeService, UrlReadService readService) {
        this.writeService = writeService; this.readService = readService;
    }

    @PostMapping("/api/v1/urls")
    public ResponseEntity<CreateUrlResponse> create(@Valid @RequestBody CreateUrlRequest request) {
        return ResponseEntity.status(201).body(writeService.create(request));
    }

    @GetMapping("/{shortCode:[a-zA-Z0-9_-]{3,50}}")
    public ResponseEntity<Void> redirect(@PathVariable String shortCode) {
        String originalUrl = readService.resolve(shortCode);
        return ResponseEntity.status(302).location(URI.create(originalUrl))
            .header(HttpHeaders.CACHE_CONTROL, "no-store").build();
    }
}
