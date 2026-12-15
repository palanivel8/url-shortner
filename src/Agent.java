package com.urlshortener.agentic.agent;

import java.util.Map;

public interface Agent {
    String name();
    String execute(String requirement, String mode, Map<String, String> context);
}
