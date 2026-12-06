# ChangeAtlas — Enterprise Change Intelligence

Deterministic, evidence-driven change-impact intelligence for enterprise Java/Spring systems.

**Not a RAG system, not an AI chatbot.** Every dependency is established by static analysis, contract extraction, and configuration resolution — with full provenance, evidence tier, and certainty.

## Status

MVP vertical slice implemented (Phase 1):

| Component | Status |
|---|---|
| Core data model (entities, edges, evidence, provenance, verdicts) | Done |
| Java structural extraction (JavaParser fallback) | Done |
| Maven POM dependency extraction | Done |
| Configuration resolution engine | Done |
| OpenAPI + Kafka contract extraction + symbol→contract binding | Done |
| PostgreSQL graph store (Flyway; H2 for local/CI) | Done |
| Change impact analyzer | Done |
| CLI (`eci analyze --base --head`) → Markdown + JSON | Done |

Not yet: Gradle, MCP, GitHub/GitLab adapters, runtime evidence adapters, SCIP-Java, SCIP-Java primary indexing.

## Quick start

```bash
mvn -q package -DskipTests
java -jar eci-cli/target/eci-cli-0.1.0-SNAPSHOT.jar analyze \
  --base main --head feature/customer-change --repo ./path/to/repo --env PROD
```

Output is a Markdown impact report plus machine-readable JSON.

## Architecture decisions

See `docs/adr/` (ADR-0001 … ADR-0010) and `docs/REPOSITORY_DISCOVERY.md`.

## Security

Source code never leaves the boundary. No LLM is used for the core dependency graph. No secrets are persisted.
