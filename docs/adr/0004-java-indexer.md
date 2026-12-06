# ADR-0004: Java indexing — SCIP-Java preferred, JavaParser/JDT fallback

Status: Accepted (greenfield)

## Context

SCIP-Java gives compiler-accurate symbol resolution but requires the repo to build and runs untrusted build code (annotation processors, plugins). Enterprise repos may not compile in isolation.

## Decision

- Primary: SCIP-Java where the repo builds successfully; indexer reports `coverage=HIGH`, `indexer=SCIP`.
- Fallback: JavaParser structural extraction with explicit reduced-quality reporting (`coverage=LOW`, `indexer=JAVAPARSER`, `symbolResolved=false`).
- Never report JavaParser heuristic relationships as compiler-confirmed.
- Per-repo `index_coverage` records build status, indexer used, symbol-resolution rate, unresolved config count.

## Security

Indexing runs build code; treat as untrusted code — containerised, no network except artifact mirror, no ambient credentials (deferred infra control).
