package dev.multiagent;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

/**
 * CLI entry point voor het Multi-Agent System.
 *
 * Gebruik:
 *   java -jar multi-agent.jar --project /pad/naar/project --feature "Beschrijving van de feature"
 *
 * Of interactief zonder argumenten:
 *   java -jar multi-agent.jar
 */
public class MultiAgentApplication {

    public static void main(String[] args) throws Exception {
        String projectPathStr = null;
        String featureDescription = null;

        // Parse CLI argumenten
        for (int i = 0; i < args.length - 1; i++) {
            if ("--project".equals(args[i])) {
                projectPathStr = args[i + 1];
            } else if ("--feature".equals(args[i])) {
                featureDescription = args[i + 1];
            }
        }

        // Interactief opvragen als argumenten ontbreken
        Scanner scanner = new Scanner(System.in);

        if (projectPathStr == null) {
            System.out.print("Project pad: ");
            projectPathStr = scanner.nextLine().trim();
        }

        if (featureDescription == null) {
            System.out.print("Feature beschrijving: ");
            featureDescription = scanner.nextLine().trim();
        }

        Path projectPath = Path.of(projectPathStr);
        if (!Files.isDirectory(projectPath)) {
            System.err.println("Fout: project pad bestaat niet of is geen directory: " + projectPath);
            System.exit(1);
        }

        // Controleer of claude CLI beschikbaar is
        ProcessBuilder check = new ProcessBuilder("claude", "--version");
        check.redirectErrorStream(true);
        Process checkProcess = check.start();
        int checkExit = checkProcess.waitFor();
        if (checkExit != 0) {
            System.err.println("Fout: `claude` CLI niet gevonden. Installeer Claude Code eerst.");
            System.exit(1);
        }

        PromptLoader promptLoader = new PromptLoader();
        AgentRunner agentRunner = new AgentRunner(promptLoader);
        Orchestrator orchestrator = new Orchestrator(agentRunner);

        orchestrator.run(featureDescription, projectPath);
    }
}
