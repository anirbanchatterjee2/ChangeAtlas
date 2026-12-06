# Compatibility and overall status

Status: Phase 0, human review pending

## Compatibility verdicts

Delegates (offline where possible):

- REST: oasdiff / openapi-diff (offline). Registry only when explicitly configured.
- Kafka/Avro: Avro SchemaCompatibility (offline). Confluent registry API only when explicitly configured.
- Shared libraries: japicmp or Revapi between versions.
- Maven: dependency analysis.

Consumer strictness is a recorded consumer fact (ObjectMapper FAIL_ON_UNKNOWN_PROPERTIES, Spring Kafka deserializer defaults, versions). Unknown strictness → verdict POTENTIALLY_BREAKING or UNVERIFIED, never COMPATIBLE.

## Overall PR status (deterministic rule set)

| Condition | Status |
|---|---|
| Any BREAKING verdict | BLOCKING |
| Any POTENTIALLY_BREAKING + coverage < 100% of direct consumers | REVIEW REQUIRED |
| All COMPATIBLE + coverage 100% | SAFE |
| Any UNVERIFIED on a direct consumer | REVIEW REQUIRED |
| No coverage | UNVERIFIED |

Coverage section always present: "analyzed N of M plausible consumers; these repos not indexed or failed to build".
