# ADR-0003: Storage — PostgreSQL system of record; H2 PostgreSQL mode for local/CI

Status: Accepted (greenfield)

## Context

No Docker or PostgreSQL server is available in this workspace; `psql` is absent. The product targets PostgreSQL for enterprise deployment.

## Decision

- System of record: PostgreSQL, managed with Flyway migrations.
- Local development and CI: H2 in PostgreSQL compatibility mode (`jdbc:h2:mem:eci;MODE=PostgreSQL`), so the same Flyway migrations run everywhere.
- Postgres runtime verification is a pre-deployment gate, not part of this greenfield build.

## Consequences

- Same DDL/migrations target both engines.
- Local tests run without external infra.
- A Postgres integration test harness must be added before on-prem deployment.
