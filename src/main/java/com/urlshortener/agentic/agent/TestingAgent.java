package com.urlshortener.agentic.agent;

import org.springframework.stereotype.Component;
import java.util.Map;

@Component
public class TestingAgent implements Agent {
    public String name() { return "testing-agent"; }
    public String execute(String requirement, String mode, Map<String,String> context) {
        return "Validation plan: unit tests for domain rules; repository integration tests for uniqueness "
            + "and persistence; API tests for validation/status codes; cache hit/miss/failure tests; "
            + "expiry boundary tests; workflow tests for DAG ordering, approval rejection, safe-stop, "
            + "retry bounds and re-planning. CI must pass before release approval. "
            + "This agent records a validation plan; it does not claim tests were executed.";
    }
}
