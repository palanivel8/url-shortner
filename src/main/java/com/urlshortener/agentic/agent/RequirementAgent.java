package com.urlshortener.agentic.agent;

import org.springframework.stereotype.Component;
import java.util.*;
import java.util.regex.Pattern;

@Component
public class RequirementAgent implements Agent {
    private static final List<Pattern> AMBIGUOUS = List.of(
        Pattern.compile("(?i)\\b(fast|quick|scalable|secure|reliable|user-friendly)\\b"),
        Pattern.compile("(?i)\\b(as needed|etc\\.?|and so on|appropriate)\\b")
    );
    public String name() { return "requirement-agent"; }
    public String execute(String requirement, String mode, Map<String,String> context) {
        List<String> questions = new ArrayList<>();
        if (requirement.length() < 40) questions.add("Acceptance criteria and measurable outcomes are not explicit.");
        if (AMBIGUOUS.stream().anyMatch(p -> p.matcher(requirement).find()))
            questions.add("Qualitative terms detected; define measurable thresholds and constraints.");
        if (!requirement.toLowerCase().contains("test"))
            questions.add("Test scope and acceptance evidence should be confirmed.");
        if (!requirement.toLowerCase().contains("security"))
            questions.add("Security and data-handling expectations should be confirmed.");
        context.put("ambiguities", String.join(" | ", questions));
        return "Normalized requirement:\n" + requirement.trim()
            + "\nMode: " + mode
            + "\nAcceptance focus: functional behavior, edge cases, security, tests, documentation and release evidence."
            + "\nOpen questions: " + (questions.isEmpty() ? "None detected by heuristic review." : String.join(" ", questions));
    }
}
