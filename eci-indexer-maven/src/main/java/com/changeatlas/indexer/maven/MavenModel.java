package com.changeatlas.indexer.maven;

import com.changeatlas.core.model.IndexerType;
import java.util.List;
import java.util.Objects;

public record MavenModel(
    String groupId,
    String artifactId,
    String version,
    String packaging,
    MavenParent parent,
    List<MavenDependency> dependencies,
    List<String> modules,
    String pomFile
) {
  public MavenModel {
    Objects.requireNonNull(groupId, "groupId");
    Objects.requireNonNull(artifactId, "artifactId");
    Objects.requireNonNull(version, "version");
    Objects.requireNonNull(dependencies, "dependencies");
    Objects.requireNonNull(modules, "modules");
    Objects.requireNonNull(pomFile, "pomFile");
  }
}
