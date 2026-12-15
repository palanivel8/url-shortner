package com.urlshortener.agentic.service;

import com.urlshortener.agentic.model.*;
import java.time.Instant;
import java.util.*;

public class WorkflowRun {
    public final String id;
    public String requirement, mode;
    public RunStatus status = RunStatus.RUNNING;
    public ApprovalStatus approvalStatus = ApprovalStatus.NOT_REQUIRED;
    public String approvalGate, approvalComment, safeStopReason;
    public final Instant createdAt = Instant.now();
    public Instant updatedAt = createdAt;
    public final LinkedHashMap<String, WorkflowTask> tasks = new LinkedHashMap<>();
    public final List<AuditEvent> audit = new ArrayList<>();
    public final LinkedHashMap<String, String> artifacts = new LinkedHashMap<>();
    public final List<String> ambiguities = new ArrayList<>();
    public long startedNanos = System.nanoTime();
    public WorkflowRun(String id, String requirement, String mode) {
        this.id=id; this.requirement=requirement; this.mode=mode;
    }
    public void event(String type, String actor, String detail) {
        audit.add(new AuditEvent(Instant.now(), type, actor, detail)); updatedAt=Instant.now();
    }
    public WorkflowRunView view() {
        return new WorkflowRunView(id, requirement, mode, status, approvalStatus, approvalGate,
            approvalComment, createdAt, updatedAt, List.copyOf(tasks.values()), List.copyOf(audit),
            Map.copyOf(artifacts), List.copyOf(ambiguities), safeStopReason);
    }
}
