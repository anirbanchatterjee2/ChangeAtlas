# ADR-0001: Stack decision — JVM-native extractors and analyzer

Status: Accepted (greenfield)

## Context

The brief's suggested table lists Python/FastAPI as the backend API, but every hard component (Java parsing, Maven dependency resolution, Spring configuration semantics, Spring config relaxation/binding, SCIP-Java) is JVM-native. A Python orchestration layer would shell out to JVM tooling across process boundaries, duplicating configuration-semantics implementation and adding serialisation boundaries.

## Decision

Build the extractors, graph, impact analyzer, compatibility checks, and CLI in Java 17, packaged as a Maven multi-module project. Expose capabilities through a thin HTTP API (Spring Boot / embedded Jetty or similar) and a CLI. Keep the MCP adapter as a separate module that wraps the same Java services.

## Consequences

- No Python/FastAPI core; Java everywhere. Team skill matches the domain.
- One consistent type system for evidence, provenance, and compatibility verdicts.
- MCP/GitHub/GitLab adapters are thin wrappers around the same Java core, not separate reimplementations.
- Polyglot boundary deferred; additional languages (Python, Go) would require new extractor implementations behind the same interfaces.

## Revisiting

If a future phase requires a Python AI-explainer layer, it can call the Java core over HTTP. That does not change this decision for the core.
