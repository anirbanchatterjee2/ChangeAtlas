# Golden Fixtures — expected outputs (human review pending)

Status: Phase 0, written BEFORE extractor code. Human review required before implementation.

## Fixture F1 — REST edge (customer-service → loan-service)

customer-service `CustomerData.java` DTO used as `@RequestBody` on `POST /customers`.
loan-service `CustomerClient.java` Feign client `name="customer-service"`.
OpenAPI `customer-service/openapi.json` declares `POST /customers` requestBody schema `CustomerData`.

Expected:
- Edge customer-service → loan-service, relationship REST_CONSUMER, evidenceKind CONFIGURATION_INFERRED (Feign) + CONTRACT_DECLARED (OpenAPI binding), certainty CONFIRMED.
- Binding: CustomerData field `customerCategory` → OpenAPI schema `CustomerData#/properties/customerCategory`.
- Change: add optional `customerCategory` → compatibility COMPATIBLE.

## Fixture F2 — Kafka edge (customer-service → customer-analytics)

customer-service `KafkaTemplate<String, CustomerData>` sends to topic `customer.events`.
customer-analytics `@KafkaListener(topics="customer.events")` deserializes to `CustomerData` (own copy, no symbol edge).

Expected:
- Edge customer-service → customer-analytics, relationship CONSUMES_EVENT, evidenceKind CONFIGURATION_INFERRED, certainty POSSIBLE (consumer owns its DTO copy → contract-linked not symbol-linked).
- Binding: CustomerData → topic `customer.events` schema.
- Change: add field → compatibility depends on consumer strictness; unknown strictness → POTENTIALLY_BREAKING.

## Fixture F3 — Shared library upgrade

shared-customer-model `CustomerData` version 1.0 → 1.1 adds method.
customer-service uses `shared-customer-model:1.0`.

Expected:
- Edge customer-service → shared-customer-model, relationship USES_LIBRARY, evidenceKind COMPILE_SYMBOL_RESOLVED, certainty CONFIRMED.
- japicmp/Revapi between 1.0 and 1.1 → compatibility verdict.

## Fixture F4 — Unresolved configuration

`spring.kafka.consumer.topic: ${app.kafka.eligibility-topic}` with no value for `app.kafka.eligibility-topic` in PROD config.

Expected:
- Relationship reported as UNRESOLVED; finding `topic=UNRESOLVED`, evidenceGap=true. Never guessed.

## Fixture F5 — Partial indexing

A repo that fails to build (missing dependency). Indexer falls back to JavaParser, `coverage=LOW`, `symbolResolved=false`.

Expected:
- Report carries coverage section: "analyzed N of M plausible consumers; repo X not indexed / failed to build".
- No verdict prints without coverage.

## Fixture F6 — Restricted repo

customer-service depends on `fraud-service` owned by accessGroup `fraud-platform`; caller is not in that group.

Expected:
- Redacted finding: `service=REDACTED`, `reason=ACCESS_RESTRICTED`, `routeTo=fraud-platform owner`. No info about fraud-service leaked.

## Evaluation dataset (small, synthetic)

| change_id | repo | change_type | affected_components | verified_breakages | label_source |
|---|---|---|---|---|---|
| CHANGE-001 | customer-service | DTO_CHANGE | [loan-service, customer-analytics] | [customer-analytics] | INCIDENT_RECORD |
| CHANGE-002 | loan-service | INTERFACE_CHANGE | [customer-service] | [] | INCIDENT_RECORD |

All labels marked `SYNTHETIC_DEMONSTRATION`. n=2; confidence intervals displayed as not meaningful.
