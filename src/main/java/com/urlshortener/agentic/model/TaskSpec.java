package com.urlshortener.agentic.model;
import java.util.List;
public record TaskSpec(String id, String name, String agent, List<String> dependencies) {}
