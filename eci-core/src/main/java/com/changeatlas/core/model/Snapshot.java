package com.changeatlas.core.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import java.time.Instant;
import java.util.Objects;

/**
 * A snapshot boundary: repo + commit + environment. Makes analysis reproducible.
 */
@JsonInclude(Include.NON_NULL)
public record Snapshot(
    String id,
    String repository,
    String commitSha,
    String environment,
    Instant indexedAt
) {
  public Snapshot {
    Objects.requireNonNull(id, "id");
    Objects.requireNonNull(repository, "repository");
    Objects.requireNonNull(commitSha, "commitSha");
    Objects.requireNonNull(environment, "environment");
    Objects.requireNonNull(indexedAt, "indexedAt");
  }
}
