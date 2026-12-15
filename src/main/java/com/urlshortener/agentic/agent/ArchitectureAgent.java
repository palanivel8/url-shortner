package com.urlshortener.agentic.agent;

import org.springframework.stereotype.Component;
import java.util.Map;

@Component
public class ArchitectureAgent implements Agent {
    public String name() { return "architecture-agent"; }
    public String execute(String requirement, String mode, Map<String,String> context) {
        return "Architecture assessment: identify API/controller, service, repository, schema, cache, "
            + "configuration and test impact. Preserve existing contracts unless the requirement explicitly "
            + "authorizes a breaking change. Review transaction boundaries, uniqueness constraints, "
            + "expiry behavior, cache consistency, observability and backward compatibility. "
            + "Classified as " + mode + " change.";
    }
}
