package com.urlshortener.agentic.service;

import org.springframework.stereotype.Component;
import java.util.Locale;

@Component
public class PolicyGuard {
    public void validateRequirement(String requirement) {
        String value = requirement.toLowerCase(Locale.ROOT);
        if (value.contains("disable authentication") || value.contains("exfiltrate")
                || value.contains("steal credentials") || value.contains("delete production data")) {
            throw new IllegalArgumentException("Requirement blocked by security policy; human security review required.");
        }
        if (requirement.length() > 12000)
            throw new IllegalArgumentException("Requirement exceeds configured size limit.");
    }
    public void validateDecision(String decision) {
        if (!"approve".equalsIgnoreCase(decision) && !"reject".equalsIgnoreCase(decision))
            throw new IllegalArgumentException("Decision must be approve or reject.");
    }
}
