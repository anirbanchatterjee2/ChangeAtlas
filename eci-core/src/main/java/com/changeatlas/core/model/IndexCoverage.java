package com.changeatlas.core.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import java.util.Objects;

/**
 * Per-repo/per-snapshot index coverage. Honest about incompleteness.
 */
@JsonInclude(Include.NON_NULL)
public record IndexCoverage(
    String id,
    String repository,
    String commitSha,
    String environment,
    IndexerType indexer,
    Boolean buildSucceeded,
    Double symbolResolutionRate,
    Integer classesIndexed,
    Integer methodsIndexed,
    Integer unresolvedConfigCount
) {
  public IndexCoverage {
    Objects.requireNonNull(id, "id");
    Objects.requireNonNull(repository, "repository");
    Objects.requireNonNull(commitSha, "commitSha");
    Objects.requireNonNull(environment, "environment");
    Objects.requireNonNull(indexer, "indexer");
  }
}
