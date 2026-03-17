# Multi-Agent System

Een Java-gebaseerd orchestratiesysteem waarbij gespecialiseerde AI-agents samenwerken om software-features te bouwen. Elke agent is een `claude` CLI subprocess met een eigen systeem-prompt en beperkte toolset.

## Architectuur

```
Gebruiker (CLI)
     │
     ▼
Orchestrator (Java)
     │
     ├─► FeatureAnalysisAgent   → analyseert codebase, maakt taakplan (JSON)
     │
     ├─► BackendAgent           → Spring Boot 3 REST API (Java 21)
     │
     ├─► FrontendAgent          → Next.js 14 App Router (TypeScript)
     │
     ├─► RestAssuredAgent       → integratietests voor de backend
     │
     └─► PlaywrightAgent        → e2e tests voor de frontend
```

Elke agent draait als een zelfstandige `claude --print` sessie met:
- een eigen **system prompt** (skill-definitie)
- een **beperkte toolset** via `--allowedTools`
- de **werkdirectory** ingesteld op het target project
- een ingebouwde **self-healing loop** (compile/build → fout → herstel, max 5x)

## Vereisten

- Java 21+
- Maven 3.9+
- [Claude Code](https://claude.ai/code) geïnstalleerd en ingelogd (`claude --version`)
- Node.js (alleen voor de Playwright agent)

## Bouwen

```bash
mvn clean install
```

## Gebruik

```bash
java -jar target/multi-agent-1.0.0-SNAPSHOT.jar \
  --project /pad/naar/jouw-project \
  --feature "Beschrijving van de feature"
```

Of interactief (zonder argumenten):

```bash
java -jar target/multi-agent-1.0.0-SNAPSHOT.jar
```

### Voorbeeld

```bash
java -jar target/multi-agent-1.0.0-SNAPSHOT.jar \
  --project ~/mijn-springboot-app \
  --feature "Voeg user registratie toe met email en wachtwoord, inclusief JWT authenticatie"
```

**Wat er dan gebeurt:**
1. `FeatureAnalysisAgent` scant de bestaande codebase en maakt een taakverdeling
2. `BackendAgent` genereert `UserController`, `UserService`, `UserRepository`, DTOs
3. `FrontendAgent` genereert een registratiepagina in Next.js
4. `RestAssuredAgent` schrijft integratietests voor de nieuwe endpoints
5. `PlaywrightAgent` schrijft e2e tests voor de registratieflow

## Agents en skills

| Agent | Specialisme | Toegestane tools |
|---|---|---|
| `FeatureAnalysisAgent` | Codebase analyse + taakplanning | Read, Glob, Grep |
| `BackendAgent` | Spring Boot 3 + H2 + JWT + OpenAPI | Read, Write, Edit, Bash, Glob, Grep |
| `FrontendAgent` | Next.js 14 + TypeScript + Tailwind + shadcn/ui | Read, Write, Edit, Bash, Glob, Grep |
| `RestAssuredAgent` | JUnit 5 integratietests (suffix: IT) | Read, Write, Edit, Bash, Glob, Grep |
| `PlaywrightAgent` | E2E tests met Page Object Model | Read, Write, Edit, Bash, Glob, Grep + MCP |

Skill-definities staan in `src/main/resources/prompts/`.

## Playwright MCP (optioneel)

Voor de Playwright agent kan de `@playwright/mcp` server worden gekoppeld:

```bash
export PLAYWRIGHT_MCP_CONFIG=/pad/naar/playwright-mcp-config.json
java -jar target/multi-agent-1.0.0-SNAPSHOT.jar ...
```

Voorbeeld `playwright-mcp-config.json`:
```json
{
  "mcpServers": {
    "playwright": {
      "command": "npx",
      "args": ["@playwright/mcp@latest"]
    }
  }
}
```

## Projectstructuur

```
src/main/java/dev/multiagent/
├── MultiAgentApplication.java   # CLI entry point
├── Orchestrator.java            # Taakcoördinatie en dispatching
├── AgentRunner.java             # ProcessBuilder wrapper voor claude CLI
├── PromptLoader.java            # Laadt skill-bestanden uit resources
└── model/
    ├── AgentType.java           # Enum: FEATURE_ANALYSIS, BACKEND, FRONTEND, RESTASSURED, PLAYWRIGHT
    ├── AgentTask.java           # { agent, description, context }
    ├── AgentResult.java         # { agentType, success, output, exitCode }
    └── FeaturePlan.java         # Lijst van AgentTask-objecten

src/main/resources/prompts/
├── feature-analysis.md          # System prompt voor FeatureAnalysisAgent
├── backend.md                   # System prompt voor BackendAgent
├── frontend.md                  # System prompt voor FrontendAgent
├── restassured.md               # System prompt voor RestAssuredAgent
└── playwright.md                # System prompt voor PlaywrightAgent
```
