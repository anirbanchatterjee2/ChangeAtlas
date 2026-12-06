package com.changeatlas.core.model;

/**
 * Relationship certainty: CONFIRMED or POSSIBLE.
 * Heuristic (T4) relationships are never CONFIRMED.
 */
public enum RelationshipCertainty {
  CONFIRMED,
  POSSIBLE
}
