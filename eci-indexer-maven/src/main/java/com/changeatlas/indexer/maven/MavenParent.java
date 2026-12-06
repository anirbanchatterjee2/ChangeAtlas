package com.changeatlas.indexer.maven;

import java.util.Objects;

public record MavenParent(
    String groupId,
    String artifactId,
    String version,
    String relativePath
) {
  public MavenParent {
    Objects.requireNonNull(groupId, "groupId");
    Objects.requireNonNull(artifactId, "artifactId");
    Objects.requireNonNull(version, "version");
  }
}
