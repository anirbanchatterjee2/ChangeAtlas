# ADR-0002: Index split — per-repo symbol index + central enterprise boundary graph

Status: Accepted (greenfield)

## Context

The brief's entity list includes Class, Method and CALLS. For hundreds of repositories that is millions of rows centrally, most never queried together, and it complicates permission boundaries and incremental indexing.

## Decision

Two levels:

1. **Per-repo symbol index** — local store (SCIP file or local index) queried on demand to answer "which contract elements does this changed symbol touch?" Answered at indexing time per repo/snapshot.
2. **Enterprise boundary graph** — PostgreSQL storing services, APIs, operations, topics, schemas, shared libraries, consumers, tables, owners, deployments, and typed edges between them.

## Consequences

- Central graph stays small and permissionable; access scoping is simpler.
- Incremental indexing is tractable (re-index one repo, update its boundary nodes/edges).
- Class/Method-level CALLS edges live only in the per-repo index; the central graph exposes them only where bound to a contract.
