# Repository Discovery — ChangeAtlas / Enterprise Change Intelligence

Status: Phase 0 output. Written before implementation. Human review of golden fixtures is pending.

## 1. What is actually in the repository

| Item | Finding |
|---|---|
| Git history | Repository initialised, branch `main`, **no commits** (`git log` fails with "does not have any commits yet"). |
| Tracked source | None. |
| Existing applications | None. |
| Existing build files | None. Maven, Gradle, npm, Python build metadata are all absent. |
| Existing tests | None. |
| Existing docs | None. |
| Existing CI | None. |
| Untracked files | `.idea/` (JetBrains project metadata only). |

**Conclusion:** this is a greenfield repository. There is no existing business application, architecture, framework, or configuration to preserve. The implementation below is a new system, not an extension of an existing one.

## 2. Available toolchain (verified on this machine)

| Tool | Version / availability | Consequence |
|---|---|---|
| Java | 17.0.2 (Oracle JDK) | Target Java 17; no virtual threads (Java 21+), no newer language features. |
| Maven | 3.8.5, network access to Maven Central verified | Multi-module Maven build is viable. |
| Gradle | Not installed | Gradle project extraction cannot be build-verified. Maven is the MVP build system. |
| Git | 2.45.1 | CLI diff ingestion is viable. |
| Docker | Not installed | No Testcontainers / real PostgreSQL during this build. |
| PostgreSQL client/server | Not installed (`psql` absent) | PostgreSQL schema is designed and migrated with Flyway, but only H2 in PostgreSQL compatibility mode can be exercised locally. |
| Python | 3.15.1 | Not used; stack decision is JVM (see ADR-0001). |
| Node | 26.13.0 | Not used for the core. |

## 3. What can be validated with available source material

Because no enterprise repositories are accessible from this workspace, **no real cross-repository dependency can be discovered here**. The following must be built as synthetic fixtures and clearly marked as synthetic:

- Two or more interconnected Spring Boot services.
- A shared Maven contract/library module.
- REST provider + OpenAPI contract + Feign/RestTemplate consumers.
- Kafka producer + topic + consumers.
- Profile/Helm-specific configuration and unresolved configuration.
- Environment separation (PROD vs UAT).
- A restricted repository for access-control tests.
- A repository with partial/failed indexing.

Validation must not claim real enterprise coverage. Golden fixtures are authored explicitly and should be human-reviewed. A public-repository smoke test is recommended but cannot be executed as part of this greenfield build without network/code-usage approval (see `docs/LIMITATIONS.md`).

## 4. What is deliberately not assumed

- No GitHub/GitLab credentials or accessible remote repositories.
- No production Kafka, schema registry, API gateway, Vault, or Spring Cloud Config server.
- No ability to compile arbitrary enterprise repositories.
- No Postgres instance; migration compatibility is designed but not runtime-verified against Postgres in this environment.
- No LLM/API keys are used. The product does not require external model calls.

## 5. Initial architecture decisions made after discovery

| Decision | Rationale | ADR |
|---|---|---|
| Java 17 + Maven multi-module | The hard parts (Java parsing, Maven resolution, Spring config semantics, SCIP-Java) are JVM-native. A Python orchestration layer would add a polyglot boundary without reducing risk. | `docs/adr/0001-stack.md` |
| Two-level index: local per-repo symbol index + central boundary graph | Avoid storing millions of Class/Method/CALLS rows centrally; keep the enterprise graph small and permissionable. | `docs/adr/0002-index-split.md` |
| PostgreSQL as system of record; H2 PostgreSQL-mode for local/CI | No Docker/Postgres available locally. Flyway migrations are written for both; Postgres runtime verification is still required. | `docs/adr/0003-storage.md` |
| SCIP-Java preferred, JavaParser fallback | SCIP is compiler-accurate but requires successful builds and runs untrusted code. JavaParser is the honest fallback with explicit reduced-quality reporting. | `docs/adr/0004-java-indexer.md` |
| Contract binding is a first-class step | A changed DTO only matters if it is bound to an API schema or Kafka schema; duplicated consumer DTOs require contract-identity linking. | `docs/adr/0005-contract-binding.md` |
| Workspace manifest + strict entity resolution | Service names differ across Feign, OpenAPI, Helm, repos; guessing is not allowed. | `docs/adr/0006-entity-resolution.md` |
| Edges and evidence split; deployments and coverage modelled | Real evidence accumulates; breakage depends on deployed versions; absence of evidence is not safety. | `docs/adr/0007-evidence-and-coverage.md` |
| Unordered evidence kind + certainty + compatibility axes | T1–T5 conflates unrelated properties; runtime is different, not simply stronger/weaker. | `docs/adr/0008-taxonomy.md` |
| Maven only in MVP; Gradle behind an interface | Gradle requires executing build logic; doubles risk. | `docs/adr/0009-build-scope.md` |
| Runtime evidence adapters deferred; import contract defined now | The vertical slice must first prove static contract binding. | `docs/adr/0010-runtime-scope.md` |

## 6. Phase 0 deliverables produced

- `docs/REPOSITORY_DISCOVERY.md` (this file)
- `docs/adr/0001-stack.md` … `0010-runtime-scope.md`
- `docs/WORKSPACE_MANIFEST.md` (manifest + entity resolution schema)
- `docs/GOLDEN_FIXTURES.md` (fixtures and expected outputs, human review pending)
- `docs/EVIDENCE_TAXONOMY.md`
- `docs/COMPATIBILITY_AND_STATUS.md`

## 7. Honesty statement

The repository contains no enterprise data. Any report produced by this implementation from the bundled fixtures is **synthetic demonstration output**, not evidence of real-world precision or recall. The evaluation module reports sample size and confidence intervals, and demo labels are labelled `SYNTHETIC_DEMONSTRATION`.
