# ADR-0009: Build scope — Maven only in MVP; Gradle behind an interface

Status: Accepted (greenfield)

## Context

Gradle dependency resolution executes build logic, doubling work and risk. Maven is available and verified on this machine.

## Decision

MVP: Maven dependency extraction (direct, transitive where resolvable, internal shared libs, parent POM, module relationships, versions). Gradle supported behind the same interface, unimplemented in MVP.
