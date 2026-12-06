package com.changeatlas.core.model;

/**
 * Typed relationship between two entities in the enterprise boundary graph.
 */
public enum EdgeRelationship {
  CONTAINS,
  IMPORTS,
  CALLS,
  DEPENDS_ON,
  IMPLEMENTS,
  EXPOSES_API,
  CONSUMES_API,
  REST_CONSUMER,
  PRODUCES_EVENT,
  CONSUMES_EVENT,
  USES_LIBRARY,
  READS_TABLE,
  WRITES_TABLE,
  CONFIGURES,
  TESTS
}
