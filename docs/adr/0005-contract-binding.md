# ADR-0005: Contract binding — joining changed symbols to API/Kafka contracts

Status: Accepted (greenfield)

## Context

The brief extracts DTOs, OpenAPI, Kafka producers and consumers but never specifies the step connecting a changed Java symbol to the contract elements it feeds. That join is the heart of the product:

- DTO used as `@RequestBody` / return type → resolves to an OpenAPI schema.
- DTO as value type of `KafkaTemplate<K,V>` / configured serializer → resolves to a topic schema.
- Consumer deserialization type → resolves to the consumer's view of the contract.

Hard case: consumers often define their **own copy** of a DTO. No symbol edge exists; the only link is topic/contract identity. Those consumers must be reported as contract-linked, not symbol-linked.

## Decision

Contract binding is a first-class pipeline stage producing explicit `symbol→contract` bindings with evidence, tier, and provenance. Bound contracts feed impact analysis; contract-linked consumers (no symbol edge) are reported separately with `certainty=POSSIBLE`.
