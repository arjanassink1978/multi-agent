package dev.multiagent.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AgentTask(
        AgentType agent,
        String description,
        String context
) {
}
