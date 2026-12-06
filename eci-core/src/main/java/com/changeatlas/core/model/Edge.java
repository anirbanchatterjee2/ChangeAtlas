package com.changeatlas.core.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * A typed relationship between two entities. Evidence lives in EdgeEvidence (many per edge).
 */
@JsonInclude(Include.NON_NULL)
public record Edge(
    String id,
    String sourceEntityId,
    String targetEntityId,
    EdgeRelationship relationship,
    String environment,
    String commitSha,
    RelationshipCertainty certainty,
    List<String> evidenceKinds,
    Instant lastObserved,
    Boolean redacted,
    String redactedReason
) {
  public Edge {
    Objects.requireNonNull(id, "id");
    Objects.requireNonNull(sourceEntityId, "sourceEntityId");
    Objects.requireNonNull(targetEntityId, "targetEntityId");
    Objects.requireNonNull(relationship, "relationship");
    Objects.requireNonNull(environment, "environment");
    Objects.requireNonNull(commitSha, "commitSha");
    Objects.requireNonNull(certainty, "certainty");
    Objects.requireNonNull(evidenceKinds, "evidenceKinds");
  }
}
