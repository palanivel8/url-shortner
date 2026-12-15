package com.urlshortener.agentic.agent;

import org.springframework.stereotype.Component;
import java.util.Map;

@Component
public class ImplementationAgent implements Agent {
    public String name() { return "implementation-agent"; }
    public String execute(String requirement, String mode, Map<String,String> context) {
        return "Implementation proposal (not auto-applied):\n"
            + "- Change plan derived from approved requirement and architecture artifacts.\n"
            + "- Keep edits within the reviewed application scope.\n"
            + "- Require a human-reviewed patch/PR before modifying a protected branch.\n"
            + "- Record changed files, migration needs, compatibility impact and rollback steps.\n"
            + "Autonomous source mutation is disabled in this reference prototype.";
    }
}
