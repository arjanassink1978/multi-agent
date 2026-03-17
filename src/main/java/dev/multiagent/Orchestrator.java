package dev.multiagent;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.multiagent.model.AgentResult;
import dev.multiagent.model.AgentTask;
import dev.multiagent.model.AgentType;
import dev.multiagent.model.FeaturePlan;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Coördineert de uitvoering van een feature-verzoek via meerdere claude-agents.
 *
 * Flow:
 * 1. Stel verduidelijkingsvragen aan de gebruiker
 * 2. Spawn FeatureAnalysisAgent → retourneert JSON FeaturePlan
 * 3. Dispatch taken naar specialist-agents
 * 4. Rapporteer resultaten
 */
public class Orchestrator {

    private final AgentRunner agentRunner;
    private final ObjectMapper objectMapper;
    private final Scanner scanner;

    public Orchestrator(AgentRunner agentRunner) {
        this.agentRunner = agentRunner;
        this.objectMapper = new ObjectMapper();
        this.scanner = new Scanner(System.in);
    }

    public void run(String featureDescription, Path projectPath) throws IOException, InterruptedException {
        System.out.println("\n=== Multi-Agent System ===");
        System.out.println("Project: " + projectPath);
        System.out.println("Feature: " + featureDescription);
        System.out.println();

        // Stap 1: optionele verduidelijkingsvraag aan gebruiker
        String enrichedDescription = askClarifyingQuestions(featureDescription);

        // Stap 2: FeatureAnalysisAgent → JSON FeaturePlan
        System.out.println("[FeatureAnalysisAgent] Analyseert codebase en maakt plan...");
        AgentTask analysisTask = new AgentTask(
                AgentType.FEATURE_ANALYSIS,
                enrichedDescription,
                null
        );
        AgentResult analysisResult = agentRunner.run(analysisTask, projectPath, true);

        if (!analysisResult.success()) {
            System.err.println("[FOUT] FeatureAnalysisAgent mislukt (exit " + analysisResult.exitCode() + ")");
            System.err.println(analysisResult.output());
            return;
        }

        // Stap 3: parse JSON naar FeaturePlan
        FeaturePlan plan = parsePlan(analysisResult.output());
        if (plan == null || plan.tasks().isEmpty()) {
            System.err.println("[FOUT] Geen taken ontvangen van FeatureAnalysisAgent.");
            System.err.println("Output was:\n" + analysisResult.output());
            return;
        }

        System.out.println("[Plan] " + plan.tasks().size() + " taken gevonden:");
        plan.tasks().forEach(t -> System.out.println("  - [" + t.agent() + "] " + t.description()));
        System.out.println();

        // Stap 4: dispatch naar specialist-agents
        List<AgentResult> results = new ArrayList<>();
        for (AgentTask task : plan.tasks()) {
            System.out.println("[" + task.agent() + "] Start: " + task.description());
            AgentResult result = agentRunner.run(task, projectPath, false);
            results.add(result);
            String status = result.success() ? "Klaar" : "MISLUKT (exit " + result.exitCode() + ")";
            System.out.println("[" + task.agent() + "] " + status);
            System.out.println();
        }

        // Stap 5: samenvatting
        long succeeded = results.stream().filter(AgentResult::success).count();
        System.out.println("=== Klaar: " + succeeded + "/" + results.size() + " taken geslaagd ===");
    }

    private String askClarifyingQuestions(String featureDescription) {
        System.out.println("Heb je aanvullende context voor de agents? (Enter om over te slaan)");
        System.out.print("> ");
        String extra = scanner.nextLine().trim();
        if (extra.isBlank()) {
            return featureDescription;
        }
        return featureDescription + "\n\nAanvullende context van de gebruiker:\n" + extra;
    }

    private FeaturePlan parsePlan(String output) {
        // Zoek JSON-array in de output (agent kan ook tekst voor/na de JSON produceren)
        int start = output.indexOf('[');
        int end = output.lastIndexOf(']');
        if (start == -1 || end == -1 || end < start) {
            return null;
        }
        String json = output.substring(start, end + 1);
        try {
            List<AgentTask> tasks = objectMapper.readValue(
                    json,
                    objectMapper.getTypeFactory().constructCollectionType(List.class, AgentTask.class)
            );
            return new FeaturePlan(tasks);
        } catch (JsonProcessingException e) {
            System.err.println("[WARN] JSON parse fout: " + e.getMessage());
            return null;
        }
    }
}
