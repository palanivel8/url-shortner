package com.urlshortener.agentic.model;
import jakarta.validation.constraints.NotBlank;
public record ReplanRequest(@NotBlank String updatedRequirement, String reason) {}
