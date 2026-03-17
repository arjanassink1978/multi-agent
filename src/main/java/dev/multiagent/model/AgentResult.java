package dev.multiagent.model;

public record AgentResult(
        AgentType agentType,
        boolean success,
        String output,
        int exitCode
) {
}
