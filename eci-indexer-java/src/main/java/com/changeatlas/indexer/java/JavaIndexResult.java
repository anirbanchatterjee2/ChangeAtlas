package com.changeatlas.indexer.java;

import com.changeatlas.core.model.IndexCoverage;
import com.changeatlas.core.model.IndexerType;
import java.util.List;
import java.util.Objects;

/**
 * Result of indexing a single Java repository snapshot.
 */
public record JavaIndexResult(
    String repository,
    String commitSha,
    String environment,
    IndexerType indexer,
    Boolean buildSucceeded,
    List<JavaClass> classes,
    Integer classesIndexed,
    Integer methodsIndexed,
    Double symbolResolutionRate,
    String note
) {
  public JavaIndexResult {
    Objects.requireNonNull(repository, "repository");
    Objects.requireNonNull(commitSha, "commitSha");
    Objects.requireNonNull(environment, "environment");
    Objects.requireNonNull(indexer, "indexer");
    Objects.requireNonNull(classes, "classes");
    Objects.requireNonNull(note, "note");
  }

  public IndexCoverage toIndexCoverage(String id) {
    return new IndexCoverage(
        id,
        repository,
        commitSha,
        environment,
        indexer,
        buildSucceeded,
        symbolResolutionRate,
        classesIndexed,
        methodsIndexed,
        null // unresolvedConfigCount handled by config engine
    );
  }
}
