package com.urlshortener.agentic.model;
public record MetricsView(long totalRuns, long successfulRuns, long failedRuns,
    long stoppedRuns, long approvalGates, long retryCount, long rollbackCount,
    double successRate, double averageDurationMillis) {}
