package com.changeatlas.core.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import java.util.List;
import java.util.Objects;

/**
 * Coverage of a repository snapshot. Honest about what was NOT analyzed.
 */
@JsonInclude(Include.NON_NULL)
public record CoverageReport(
    String repository,
    String commitSha,
    String environment,
    IndexerType indexer,
    Boolean buildSucceeded,
    Double symbolResolutionRate,
    Integer classesIndexed,
    Integer methodsIndexed,
    Integer unresolvedConfigCount,
    List<String> unreachableRepos,
    String note
) {
  public CoverageReport {
    Objects.requireNonNull(repository, "repository");
    Objects.requireNonNull(commitSha, "commitSha");
    Objects.requireNonNull(environment, "environment");
    Objects.requireNonNull(indexer, "indexer");
    Objects.requireNonNull(unreachableRepos, "unreachableRepos");
  }
}
