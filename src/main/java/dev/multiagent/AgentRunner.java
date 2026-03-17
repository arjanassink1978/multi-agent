package dev.multiagent;

import dev.multiagent.model.AgentResult;
import dev.multiagent.model.AgentTask;
import dev.multiagent.model.AgentType;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Spawnt een `claude` CLI subprocess voor een gegeven AgentTask.
 * Elke agent krijgt zijn eigen system prompt (skills.md) en een beperkte toolset.
 */
public class AgentRunner {

    private static final Map<AgentType, String> ALLOWED_TOOLS = Map.of(
            AgentType.FEATURE_ANALYSIS, "Read,Glob,Grep",
            AgentType.BACKEND,          "Read,Write,Edit,Bash,Glob,Grep",
            AgentType.FRONTEND,         "Read,Write,Edit,Bash,Glob,Grep",
            AgentType.RESTASSURED,      "Read,Write,Edit,Bash,Glob,Grep",
            AgentType.PLAYWRIGHT,       "Read,Write,Edit,Bash,Glob,Grep"
    );

    private final PromptLoader promptLoader;

    public AgentRunner(PromptLoader promptLoader) {
        this.promptLoader = promptLoader;
    }

    /**
     * Voert een AgentTask uit door een `claude --print` subprocess te spawnen.
     *
     * @param task        De taak voor de agent
     * @param projectPath Het pad naar het target project
     * @param captureOutput Als true wordt stdout gecaptured en teruggegeven (voor JSON parsing).
     *                      Als false wordt stdout/stderr doorgegeven aan de terminal (voor interactieve agents).
     */
    public AgentResult run(AgentTask task, Path projectPath, boolean captureOutput) throws IOException, InterruptedException {
        String systemPrompt = promptLoader.load(task.agent());
        String tools = ALLOWED_TOOLS.get(task.agent());

        String taskInput = task.context() != null && !task.context().isBlank()
                ? task.description() + "\n\nContext:\n" + task.context()
                : task.description();

        List<String> command = new ArrayList<>(List.of(
                "claude",
                "--print",
                "--system-prompt", systemPrompt,
                "--allowedTools", tools,
                taskInput
        ));

        // PlaywrightAgent: koppel de Playwright MCP server als die geconfigureerd is
        String playwrightMcpConfig = System.getenv("PLAYWRIGHT_MCP_CONFIG");
        if (task.agent() == AgentType.PLAYWRIGHT && playwrightMcpConfig != null) {
            command.addAll(List.of("--mcp-config", playwrightMcpConfig));
        }

        ProcessBuilder pb = new ProcessBuilder(command);
        pb.directory(projectPath.toFile());

        if (captureOutput) {
            pb.redirectErrorStream(true); // stderr naar stdout
        } else {
            pb.inheritIO();
        }

        Process process = pb.start();

        String output = "";
        if (captureOutput) {
            try (InputStream is = process.getInputStream()) {
                output = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            }
        }

        int exitCode = process.waitFor();
        return new AgentResult(task.agent(), exitCode == 0, output, exitCode);
    }
}
