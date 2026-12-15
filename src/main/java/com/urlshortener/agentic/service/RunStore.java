package com.urlshortener.agentic.service;

import org.springframework.stereotype.Component;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RunStore {
    private final Map<String, WorkflowRun> runs = new ConcurrentHashMap<>();
    public void save(WorkflowRun run) { runs.put(run.id, run); }
    public WorkflowRun get(String id) {
        WorkflowRun run = runs.get(id);
        if (run == null) throw new NoSuchElementException("Workflow run not found: " + id);
        return run;
    }
    public Collection<WorkflowRun> all() { return List.copyOf(runs.values()); }
}
