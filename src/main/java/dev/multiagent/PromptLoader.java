package dev.multiagent;

import dev.multiagent.model.AgentType;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Laadt system-prompt bestanden vanuit resources/prompts/.
 */
public class PromptLoader {

    private static final Map<AgentType, String> PROMPT_FILES = Map.of(
            AgentType.FEATURE_ANALYSIS, "prompts/feature-analysis.md",
            AgentType.BACKEND,          "prompts/backend.md",
            AgentType.FRONTEND,         "prompts/frontend.md",
            AgentType.RESTASSURED,      "prompts/restassured.md",
            AgentType.PLAYWRIGHT,       "prompts/playwright.md"
    );

    public String load(AgentType agentType) {
        String resourcePath = PROMPT_FILES.get(agentType);
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
            if (is == null) {
                throw new IllegalStateException("Prompt niet gevonden: " + resourcePath);
            }
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Fout bij laden prompt: " + resourcePath, e);
        }
    }
}
