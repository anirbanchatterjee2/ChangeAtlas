package com.changeatlas.core.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import java.time.Instant;
import java.util.Objects;

/**
 * One piece of evidence supporting an edge, with its own kind, location, commit, and observation window.
 */
@JsonInclude(Include.NON_NULL)
public record EdgeEvidence(
    String id,
    String edgeId,
    EvidenceKind evidenceKind,
    String evidenceLocation,
    String evidenceSnippet,
    String commitSha,
    Instant observedAt,
    Instant observationWindowStart,
    Instant observationWindowEnd,
    String source
) {
  public EdgeEvidence {
    Objects.requireNonNull(id, "id");
    Objects.requireNonNull(edgeId, "edgeId");
    Objects.requireNonNull(evidenceKind, "evidenceKind");
    Objects.requireNonNull(commitSha, "commitSha");
  }
}
