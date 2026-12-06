# ADR-0007: Edges vs evidence — deployments and coverage modelled

Status: Accepted (greenfield)

## Context

The example JSON puts one provenance record per edge. Real relationships accumulate static + config + runtime evidence, each with its own kind, location, commit, observation window. Breakage depends on what is deployed, not what is on main.

## Decision

Model:

- `edge` (source, target, relationship, environment) — one row per typed relationship.
- `edge_evidence` (many per edge: kind, location, snapshot/commit, observed-at, observation window).
- `snapshot` (repo, commit, environment) — reproducibility boundary.
- `deployment` (service, environment, artifact version, commit) — breakage depends on deployed version.
- `index_coverage` (per repo/snapshot: build status, indexer, symbol-resolution rate, unresolved config count).
- `access_scope` on every row from day one so Postgres row-level security stays possible.

Absence of an edge in partially indexed code is not safety; every report carries a coverage section.
