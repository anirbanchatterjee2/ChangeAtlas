package com.changeatlas.core.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import java.time.Instant;
import java.util.Objects;

/**
 * Provenance for an indexed entity or edge: where the evidence came from and at what version.
 */
@JsonInclude(Include.NON_NULL)
public record Provenance(
    String repository,
    String commitSha,
    String environment,
    String evidenceLocation,   // file path within the repo
    Instant indexedAt,
    IndexerType indexer,
    Double symbolResolutionRate // 0..1, null when not applicable
) {
  public Provenance {
    Objects.requireNonNull(repository, "repository");
    Objects.requireNonNull(commitSha, "commitSha");
    Objects.requireNonNull(environment, "environment");
    Objects.requireNonNull(indexer, "indexer");
  }
}
