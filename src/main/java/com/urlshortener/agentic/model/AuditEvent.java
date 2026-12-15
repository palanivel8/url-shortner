package com.urlshortener.agentic.model;
import java.time.Instant;
public record AuditEvent(Instant timestamp, String eventType, String actor, String detail) {}
