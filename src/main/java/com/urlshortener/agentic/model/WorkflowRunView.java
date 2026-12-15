package com.urlshortener.agentic.model;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record WorkflowRunView(
    String runId, String requirement, String mode, RunStatus status,
    ApprovalStatus approvalStatus, String approvalGate, String approvalComment,
    Instant createdAt, Instant updatedAt, List<WorkflowTask> tasks,
    List<AuditEvent> auditTrail, Map<String, String> artifacts,
    List<String> detectedAmbiguities, String safeStopReason
) {}
