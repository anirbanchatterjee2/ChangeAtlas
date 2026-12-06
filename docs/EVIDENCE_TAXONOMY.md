# Evidence Taxonomy

Stores an unordered `evidence_kind`; derived axes are relationship certainty and compatibility verdict. These are separate concepts and must not be collapsed.

## evidence_kind

| Kind | Meaning | Example |
|---|---|---|
| COMPILE_SYMBOL_RESOLVED | Compiler/symbol-resolved reference | Direct shared-library import |
| CONTRACT_DECLARED | Contract-declared | OpenAPI schema, Kafka schema |
| CONFIGURATION_INFERRED | Configuration or annotation inferred | @KafkaListener, Feign `name=`, RestTemplate URL |
| HEURISTIC | Heuristic | String matching, naming similarity |
| RUNTIME_OBSERVED | Runtime observed | Kafka assignment, gateway access log (time-bounded) |

## Relationship certainty

| Value | Meaning |
|---|---|
| CONFIRMED | Multiple strong evidence kinds agree; symbol or contract resolved |
| POSSIBLE | Single weak inference; contract-linked but not symbol-linked; unresolved config |

T4 heuristic relationships are NEVER reported as confirmed dependencies.

## Compatibility verdict

| Value | Meaning |
|---|---|
| COMPATIBLE | Verified against actual schema compatibility policy |
| POTENTIALLY_BREAKING | May break depending on consumer strictness / policy not inspected |
| BREAKING | Confirmed breaking against policy |
| UNVERIFIED | Cannot determine (missing contract, missing policy, unknown consumer strictness) |

Unverified is NOT a dependency classification; it is a compatibility outcome.

## Freshness / completeness

Tracked separately as `lastObserved`, `observationWindow`, `indexCoverage`. Not part of evidence_kind.
