package dev.multiagent;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.multiagent.model.AgentResult;
import dev.multiagent.model.AgentTask;
import dev.multiagent.model.AgentType;
import dev.multiagent.model.FeaturePlan;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrchestratorTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void featurePlan_deserializesCorrectlyFromJson() throws Exception {
        String json = """
                [
                  {"agent": "BACKEND", "description": "Maak UserController", "context": "Package dev.multiagent"},
                  {"agent": "RESTASSURED", "description": "Test de /users endpoints", "context": "Port 8080"}
                ]
                """;

        List<AgentTask> tasks = objectMapper.readValue(
                json,
                objectMapper.getTypeFactory().constructCollectionType(List.class, AgentTask.class)
        );

        FeaturePlan plan = new FeaturePlan(tasks);

        assertEquals(2, plan.tasks().size());
        assertEquals(AgentType.BACKEND, plan.tasks().get(0).agent());
        assertEquals("Maak UserController", plan.tasks().get(0).description());
        assertEquals(AgentType.RESTASSURED, plan.tasks().get(1).agent());
    }

    @Test
    void agentResult_tracksSuccessAndOutput() {
        AgentResult result = new AgentResult(AgentType.BACKEND, true, "UserController.java aangemaakt", 0);
        assertTrue(result.success());
        assertEquals("UserController.java aangemaakt", result.output());
        assertEquals(AgentType.BACKEND, result.agentType());
    }

    @Test
    void featurePlan_withEmptyTaskList_isValid() {
        FeaturePlan plan = new FeaturePlan(List.of());
        assertNotNull(plan);
        assertTrue(plan.tasks().isEmpty());
    }

    @Test
    void agentTask_jsonWithUnknownFields_isIgnored() throws Exception {
        String json = """
                {"agent": "FRONTEND", "description": "Maak loginpagina", "context": "App Router", "unknownField": "ignored"}
                """;

        AgentTask task = objectMapper.readValue(json, AgentTask.class);
        assertEquals(AgentType.FRONTEND, task.agent());
        assertEquals("Maak loginpagina", task.description());
    }
}
