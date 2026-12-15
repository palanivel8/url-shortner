package com.urlshortener.agentic.service;

import com.urlshortener.agentic.agent.*;
import com.urlshortener.agentic.model.*;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class AgenticOrchestrator {
    private static final int MAX_ATTEMPTS = 2;
    private final RunStore store;
    private final PolicyGuard policy;
    private final RequirementAgent requirementAgent;
    private final PlanningAgent planningAgent;
    private final ArchitectureAgent architectureAgent;
    private final ImplementationAgent implementationAgent;
    private final TestingAgent testingAgent;
    private final DocumentationAgent documentationAgent;
    private final ExecutorService executor = Executors.newFixedThreadPool(3);
    private final AtomicLong retries = new AtomicLong();
    private final AtomicLong rollbacks = new AtomicLong();
    private final AtomicLong approvalGates = new AtomicLong();

    public AgenticOrchestrator(RunStore store, PolicyGuard policy, RequirementAgent requirementAgent,
            PlanningAgent planningAgent, ArchitectureAgent architectureAgent,
            ImplementationAgent implementationAgent, TestingAgent testingAgent,
            DocumentationAgent documentationAgent) {
        this.store=store; this.policy=policy; this.requirementAgent=requirementAgent;
        this.planningAgent=planningAgent; this.architectureAgent=architectureAgent;
        this.implementationAgent=implementationAgent; this.testingAgent=testingAgent;
        this.documentationAgent=documentationAgent;
    }

    public WorkflowRunView create(WorkflowRequest request) {
        policy.validateRequirement(request.requirement());
        String mode = normalizeMode(request.mode());
        WorkflowRun run = new WorkflowRun(UUID.randomUUID().toString(), request.requirement(), mode);
        store.save(run);
        run.event("RUN_CREATED", "user", "Workflow created in " + mode + " mode.");
        buildGraph(run);
        executePreApproval(run);
        return run.view();
    }

    private String normalizeMode(String mode) {
        if (mode == null || mode.isBlank()) return "greenfield";
        String normalized = mode.toLowerCase(Locale.ROOT);
        if (!Set.of("greenfield","brownfield","ambiguous").contains(normalized))
            throw new IllegalArgumentException("Mode must be greenfield, brownfield or ambiguous.");
        return normalized;
    }

    private void buildGraph(WorkflowRun run) {
        run.tasks.clear();
        add(run,"T1","Understand requirement","requirement-agent",List.of());
        add(run,"T2","Decompose and plan","planning-agent",List.of("T1"));
        add(run,"T3","Architecture and codebase impact","architecture-agent",List.of("T1"));
        add(run,"T4","Implementation proposal","implementation-agent",List.of("T2","T3"));
        add(run,"T5","Validation plan","testing-agent",List.of("T4"));
        add(run,"T6","Engineering documentation","documentation-agent",List.of("T5"));
        run.event("DAG_CREATED","orchestrator","Six-task dependency graph generated; T2 and T3 can execute in parallel.");
    }
    private void add(WorkflowRun r,String id,String name,String agent,List<String> deps) {
        r.tasks.put(id,new WorkflowTask(id,name,agent,deps,TaskStatus.PENDING,0,null,null,null));
    }

    private void executePreApproval(WorkflowRun run) {
        executeTask(run,"T1", requirementAgent);
        Map<String,String> ctx = new ConcurrentHashMap<>(run.artifacts);
        CompletableFuture<String> plan = CompletableFuture.supplyAsync(
            () -> planningAgent.execute(run.requirement,run.mode,ctx), executor);
        CompletableFuture<String> architecture = CompletableFuture.supplyAsync(
            () -> architectureAgent.execute(run.requirement,run.mode,ctx), executor);
        try {
            complete(run,"T2",plan.get());
            complete(run,"T3",architecture.get());
        } catch (Exception e) {
            fail(run,"T2",e); safeStop(run,"Pre-approval planning/architecture stage failed."); return;
        }
        String raw = run.artifacts.getOrDefault("ambiguities","");
        if (!raw.isBlank()) run.ambiguities.addAll(Arrays.asList(raw.split(" \\| ")));
        run.status=RunStatus.WAITING_APPROVAL;
        run.approvalStatus=ApprovalStatus.PENDING;
        run.approvalGate="IMPLEMENTATION";
        approvalGates.incrementAndGet();
        run.event("APPROVAL_REQUIRED","orchestrator","Review requirement, ambiguity list, plan and architecture before implementation.");
    }

    private void executeTask(WorkflowRun run,String id,Agent agent) {
        WorkflowTask current=run.tasks.get(id);
        java.time.Instant started=java.time.Instant.now();
        for (int attempt=1; attempt<=MAX_ATTEMPTS; attempt++) {
            run.tasks.put(id,new WorkflowTask(id,current.name(),current.agent(),current.dependsOn(),
                TaskStatus.RUNNING,attempt,null,started,null));
            try {
                String output=agent.execute(run.requirement,run.mode,run.artifacts);
                complete(run,id,output);
                return;
            } catch (Exception e) {
                if (attempt<MAX_ATTEMPTS) {
                    retries.incrementAndGet();
                    run.event("TASK_RETRY",agent.name(),id+" retry "+(attempt+1)+" of "+MAX_ATTEMPTS);
                } else {
                    fail(run,id,e);
                    safeStop(run,"Task failed after bounded retries: "+id);
                }
            }
        }
    }
    private void complete(WorkflowRun run,String id,String output) {
        WorkflowTask t=run.tasks.get(id);
        run.tasks.put(id,new WorkflowTask(id,t.name(),t.agent(),t.dependsOn(),TaskStatus.SUCCEEDED,
            t.attempts(),output,t.startedAt()==null?java.time.Instant.now():t.startedAt(),java.time.Instant.now()));
        run.artifacts.put(id,output);
        run.event("TASK_SUCCEEDED",t.agent(),id+" completed.");
    }
    private void fail(WorkflowRun run,String id,Exception e) {
        WorkflowTask t=run.tasks.get(id);
        run.tasks.put(id,new WorkflowTask(id,t.name(),t.agent(),t.dependsOn(),TaskStatus.FAILED,
            t.attempts(),e.getMessage(),t.startedAt(),java.time.Instant.now()));
        run.event("TASK_FAILED",t.agent(),id+" failed: "+e.getMessage());
    }
    private void safeStop(WorkflowRun run,String reason) {
        run.status=RunStatus.STOPPED; run.safeStopReason=reason;
        run.event("SAFE_STOP","orchestrator",reason);
    }

    public WorkflowRunView approve(String id, ApprovalRequest request) {
        WorkflowRun run=store.get(id);
        policy.validateDecision(request.decision());
        if (run.status!=RunStatus.WAITING_APPROVAL || run.approvalStatus!=ApprovalStatus.PENDING)
            throw new IllegalStateException("No pending approval for this workflow.");
        String reviewer=request.reviewer()==null?"reviewer":request.reviewer();
        run.approvalComment=request.comment();
        if ("reject".equalsIgnoreCase(request.decision())) {
            run.approvalStatus=ApprovalStatus.REJECTED; run.status=RunStatus.STOPPED;
            run.event("APPROVAL_REJECTED",reviewer,request.comment()==null?"Rejected":request.comment());
            return run.view();
        }
        run.approvalStatus=ApprovalStatus.APPROVED;
        run.event("APPROVAL_GRANTED",reviewer,"Implementation gate approved.");
        if ("IMPLEMENTATION".equals(run.approvalGate)) {
            executePostApproval(run);
        } else if ("RELEASE".equals(run.approvalGate)) {
            run.status=RunStatus.SUCCEEDED;
            run.event("RELEASE_APPROVED",reviewer,"Release readiness approved; workflow completed.");
        }
        return run.view();
    }

    private void executePostApproval(WorkflowRun run) {
        executeTask(run,"T4",implementationAgent);
        if (run.status==RunStatus.STOPPED) return;
        executeTask(run,"T5",testingAgent);
        if (run.status==RunStatus.STOPPED) return;
        executeTask(run,"T6",documentationAgent);
        if (run.status==RunStatus.STOPPED) return;
        run.status=RunStatus.WAITING_APPROVAL;
        run.approvalStatus=ApprovalStatus.PENDING;
        run.approvalGate="RELEASE";
        approvalGates.incrementAndGet();
        run.event("APPROVAL_REQUIRED","orchestrator","Review validation strategy, documentation and release risks.");
    }

    public WorkflowRunView replan(String id,ReplanRequest request) {
        WorkflowRun run=store.get(id);
        if (run.status==RunStatus.SUCCEEDED || run.status==RunStatus.ROLLED_BACK)
            throw new IllegalStateException("Completed workflow cannot be replanned; create a new run.");
        policy.validateRequirement(request.updatedRequirement());
        run.requirement=request.updatedRequirement();
        run.artifacts.clear(); run.ambiguities.clear();
        run.status=RunStatus.RUNNING; run.approvalStatus=ApprovalStatus.NOT_REQUIRED;
        run.approvalGate=null; run.approvalComment=null; run.safeStopReason=null;
        run.event("REPLAN_REQUESTED","user",request.reason()==null?"Upstream requirement changed":request.reason());
        buildGraph(run); executePreApproval(run);
        return run.view();
    }

    public WorkflowRunView stop(String id,String reason) {
        WorkflowRun run=store.get(id);
        if (run.status==RunStatus.SUCCEEDED) throw new IllegalStateException("Completed run cannot be stopped.");
        safeStop(run,reason==null?"Stopped by user.":reason);
        return run.view();
    }

    public WorkflowRunView rollback(String id,String reason) {
        WorkflowRun run=store.get(id);
        run.status=RunStatus.ROLLED_BACK;
        run.approvalStatus=ApprovalStatus.NOT_REQUIRED;
        run.event("ROLLBACK_RECORDED","user",reason==null?"Rollback checkpoint recorded; no source mutation had been applied.":reason);
        rollbacks.incrementAndGet();
        return run.view();
    }

    public MetricsView metrics() {
        var all=store.all();
        long success=all.stream().filter(r->r.status==RunStatus.SUCCEEDED).count();
        long failed=all.stream().filter(r->r.status==RunStatus.FAILED).count();
        long stopped=all.stream().filter(r->r.status==RunStatus.STOPPED).count();
        double avg=all.stream().mapToLong(r->(System.nanoTime()-r.startedNanos)/1_000_000).average().orElse(0);
        return new MetricsView(all.size(),success,failed,stopped,approvalGates.get(),retries.get(),
            rollbacks.get(),all.isEmpty()?0.0:(double)success/all.size(),avg);
    }
    public WorkflowRunView get(String id) { return store.get(id).view(); }
}
