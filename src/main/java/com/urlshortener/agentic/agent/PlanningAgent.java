package com.urlshortener.agentic.agent;

import org.springframework.stereotype.Component;
import java.util.Map;

@Component
public class PlanningAgent implements Agent {
    public String name() { return "planning-agent"; }
    public String execute(String requirement, String mode, Map<String,String> context) {
        return "Execution plan: (1) requirement baseline, (2) dependency-aware task graph, "
            + "(3) architecture and impact review, (4) human approval, (5) implementation proposal, "
            + "(6) automated validation, (7) documentation, (8) release approval. "
            + "Independent analysis tasks may run concurrently; dependent tasks wait for predecessors. "
            + "Mode=" + mode + ".";
    }
}
