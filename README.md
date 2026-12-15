# Agentic URL Shortener – integration notes

## What is included
This archive contains a replacement `src/main` tree for the supplied Spring Boot 3.4.5 / Java 21 project.
It preserves the URL shortener API and adds a controlled SDLC workflow API under `/api/v1/agentic`.

## Apply
1. Back up your current `src/main`.
2. Extract `agentic-url-shortener-src-main.zip` at the project root.
3. The archive paths begin with `src/main`, so it overlays the existing Maven layout.
4. Keep your existing `pom.xml`; the added orchestration uses Spring Web, Validation and standard Java APIs already present.
5. Run `mvn clean test` and then `mvn spring-boot:run`.

The included schema widens `url_data.short_url` to 50 characters to support the existing custom-alias validation. For an existing PostgreSQL database, apply this migration before deploying:
`ALTER TABLE url_data ALTER COLUMN short_url TYPE VARCHAR(50);`

## Agentic API
- `POST /api/v1/agentic/runs` – create a greenfield, brownfield or ambiguous workflow.
- `GET /api/v1/agentic/runs/{runId}` – inspect tasks, artifacts and audit history.
- `POST /api/v1/agentic/runs/{runId}/approvals` – approve/reject implementation or release gates.
- `POST /api/v1/agentic/runs/{runId}/replan` – replace the requirement and rebuild the graph.
- `POST /api/v1/agentic/runs/{runId}/stop` – safe-stop.
- `POST /api/v1/agentic/runs/{runId}/rollback` – record rollback checkpoint.
- `GET /api/v1/agentic/metrics` – workflow reliability counters.

Example create:
```bash
curl -X POST http://localhost:8080/api/v1/agentic/runs \
  -H 'Content-Type: application/json' \
  -d '{"requirement":"Add click analytics to short URLs with retention, privacy controls, tests and documentation.","mode":"brownfield"}'
```

Approval:
```bash
curl -X POST http://localhost:8080/api/v1/agentic/runs/RUN_ID/approvals \
  -H 'Content-Type: application/json' \
  -d '{"decision":"approve","reviewer":"engineering-lead","comment":"Plan reviewed"}'
```

## Important prototype boundaries
- The included agents are deterministic role-based agents. They produce structured planning, architecture, implementation-proposal, validation and documentation artifacts. They are not connected to an external LLM.
- The implementation agent deliberately does not edit source files, execute shell commands, push commits or deploy. A reviewed PR/patch execution adapter is a production extension, not something this prototype silently performs.
- Run state and audit history are held in memory. They are lost on restart and are not suitable as durable audit records.
- The rollback endpoint records a safe rollback decision because no source mutation is performed by this prototype.
- The testing agent creates a validation plan; it does not claim to run the test suite.
- The current dependency graph has parallel planning and architecture branches after requirement analysis, then synchronizes before implementation.
- The ambiguity detector is heuristic. A human must resolve open questions before approving implementation.
- Before production use, persist workflow state, add authenticated role-based approval, signed audit events, real CI/test execution, repository-isolated workspaces, secret scanning, policy-as-code and integration tests.
