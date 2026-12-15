package com.urlshortener.agentic.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record WorkflowRequest(
    @NotBlank @Size(max = 12000) String requirement,
    @Size(max = 30) String mode
) {}
