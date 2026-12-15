package com.urlshortener.agentic.api;

import com.urlshortener.agentic.model.*;
import com.urlshortener.agentic.service.AgenticOrchestrator;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/agentic")
public class AgenticController {
    private final AgenticOrchestrator orchestrator;
    public AgenticController(AgenticOrchestrator orchestrator) { this.orchestrator=orchestrator; }

    @PostMapping("/runs")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public WorkflowRunView create(@Valid @RequestBody WorkflowRequest request) {
        return orchestrator.create(request);
    }
    @GetMapping("/runs/{runId}")
    public WorkflowRunView get(@PathVariable String runId) { return orchestrator.get(runId); }
    @PostMapping("/runs/{runId}/approvals")
    public WorkflowRunView approve(@PathVariable String runId,@Valid @RequestBody ApprovalRequest request) {
        return orchestrator.approve(runId,request);
    }
    @PostMapping("/runs/{runId}/replan")
    public WorkflowRunView replan(@PathVariable String runId,@Valid @RequestBody ReplanRequest request) {
        return orchestrator.replan(runId,request);
    }
    @PostMapping("/runs/{runId}/stop")
    public WorkflowRunView stop(@PathVariable String runId,@RequestBody(required=false) Map<String,String> body) {
        return orchestrator.stop(runId,body==null?null:body.get("reason"));
    }
    @PostMapping("/runs/{runId}/rollback")
    public WorkflowRunView rollback(@PathVariable String runId,@RequestBody(required=false) Map<String,String> body) {
        return orchestrator.rollback(runId,body==null?null:body.get("reason"));
    }
    @GetMapping("/metrics")
    public MetricsView metrics() { return orchestrator.metrics(); }
}
