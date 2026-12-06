package com.changeatlas.core.model;

/**
 * Unordered evidence kind. Distinct from relationship certainty and compatibility verdict.
 * See docs/EVIDENCE_TAXONOMY.md
 */
public enum EvidenceKind {
  COMPILE_SYMBOL_RESOLVED,
  CONTRACT_DECLARED,
  CONFIGURATION_INFERRED,
  HEURISTIC,
  RUNTIME_OBSERVED
}
