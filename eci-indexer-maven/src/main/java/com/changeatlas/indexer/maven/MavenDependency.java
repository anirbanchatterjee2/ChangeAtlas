package com.changeatlas.indexer.maven;

import java.util.Objects;

public record MavenDependency(
    String groupId,
    String artifactId,
    String version,
    String scope,
    Boolean optional,
    Boolean internal  // true when resolved to a workspace/shared lib
) {
  public MavenDependency {
    Objects.requireNonNull(groupId, "groupId");
    Objects.requireNonNull(artifactId, "artifactId");
  }
}
