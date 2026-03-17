package dev.multiagent;

import dev.multiagent.model.AgentResult;
import dev.multiagent.model.AgentTask;
import dev.multiagent.model.AgentType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AgentRunnerTest {

    @Test
    void agentTask_withContextAndDescription_isValid() {
        AgentTask task = new AgentTask(AgentType.BACKEND, "Maak UserController", "Gebruik package dev.multiagent");
        assertNotNull(task.description());
        assertNotNull(task.context());
        assertEquals(AgentType.BACKEND, task.agent());
    }

    @Test
    void agentTask_withNullContext_isValid() {
        AgentTask task = new AgentTask(AgentType.FEATURE_ANALYSIS, "Analyseer de codebase", null);
        assertNotNull(task);
        assertNull(task.context());
    }

    @Test
    void agentResult_failureOnNonZeroExitCode() {
        AgentResult result = new AgentResult(AgentType.BACKEND, false, "error output", 1);
        assertFalse(result.success());
        assertEquals(1, result.exitCode());
    }

    @Test
    void agentResult_successOnZeroExitCode() {
        AgentResult result = new AgentResult(AgentType.FRONTEND, true, "done", 0);
        assertTrue(result.success());
        assertEquals(0, result.exitCode());
    }

    @Test
    void agentType_allValuesPresent() {
        assertEquals(5, AgentType.values().length);
        assertNotNull(AgentType.valueOf("FEATURE_ANALYSIS"));
        assertNotNull(AgentType.valueOf("BACKEND"));
        assertNotNull(AgentType.valueOf("FRONTEND"));
        assertNotNull(AgentType.valueOf("RESTASSURED"));
        assertNotNull(AgentType.valueOf("PLAYWRIGHT"));
    }
}
