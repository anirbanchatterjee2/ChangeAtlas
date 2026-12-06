# ADR-0010: Runtime evidence scope — import contract defined now, adapters deferred

Status: Accepted (greenfield)

## Context

Kafka Admin API, consumer groups, ACLs, gateway logs require live infra/credentials, which must not be required during initial development.

## Decision

Define the runtime evidence import interface and fixture format now. Implement static + config adapters in the vertical slice. Runtime adapters (Kafka Admin, gateway logs) implemented after the slice is accepted.
