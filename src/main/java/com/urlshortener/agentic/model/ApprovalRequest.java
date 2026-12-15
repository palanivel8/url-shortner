package com.urlshortener.agentic.model;
import jakarta.validation.constraints.NotBlank;
public record ApprovalRequest(@NotBlank String decision, String reviewer, String comment) {}
