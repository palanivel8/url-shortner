package com.urlshortener.agentic.agent;

import org.springframework.stereotype.Component;
import java.util.Map;

@Component
public class DocumentationAgent implements Agent {
    public String name() { return "documentation-agent"; }
    public String execute(String requirement, String mode, Map<String,String> context) {
        return "Documentation package: requirement baseline, assumptions/open questions, task graph, "
            + "architecture decisions, API/schema changes, test evidence, operational risks, deployment "
            + "steps, rollback procedure and release checklist.";
    }
}
