# ADR-0008: Evidence taxonomy — kind, certainty, compatibility are separate axes

Status: Accepted (greenfield)

## Context

T1–T5 conflates evidence kind, strength, freshness, and completeness. Runtime-observed is different (time-bounded, no field-level detail), not simply stronger than config-inferred. "Unverified" appears in both dependency classification and compatibility outcomes — two different concepts.

## Decision

Store an unordered `evidence_kind` enum:

- COMPILE_SYMBOL_RESOLVED
- CONTRACT_DECLARED (OpenAPI / Kafka schema)
- CONFIGURATION_INFERRED (@KafkaListener, Feign URL)
- HEURISTIC (string matching, naming similarity)
- RUNTIME_OBSERVED (Kafka assignment, gateway access log)

Derived axes:

- **Relationship certainty**: CONFIRMED / POSSIBLE (never "T4 confirmed").
- **Compatibility verdict**: COMPATIBLE / POTENTIALLY_BREAKING / BREAKING / UNVERIFIED.

Overall PR status (e.g. REVIEW REQUIRED) computed by deterministic rule set from findings + coverage.
