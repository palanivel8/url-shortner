package com.urlshortener.agentic.model;

import java.time.Instant;
import java.util.List;

public record WorkflowTask(
    String id, String name, String agent, List<String> dependsOn,
    TaskStatus status, int attempts, String output, Instant startedAt, Instant completedAt
) {}
