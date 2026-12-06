package com.changeatlas.config;

import com.changeatlas.core.model.IndexCoverage;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Result of resolving a service's configuration for an environment.
 */
public record ConfigurationResolutionResult(
    String serviceId,
    String repository,
    String environment,
    Map<String,String> resolvedProperties,
    List<UnresolvedRef> unresolvedRefs,
    List<ConfigSource> sources,
    IndexCoverage coverage
) {
  public ConfigurationResolutionResult {
    Objects.requireNonNull(serviceId, "serviceId");
    Objects.requireNonNull(repository, "repository");
    Objects.requireNonNull(environment, "environment");
    Objects.requireNonNull(resolvedProperties, "resolvedProperties");
    Objects.requireNonNull(unresolvedRefs, "unresolvedRefs");
    Objects.requireNonNull(sources, "sources");
    Objects.requireNonNull(coverage, "coverage");
  }

  public boolean hasUnresolved() {
    return !unresolvedRefs.isEmpty();
  }
}
