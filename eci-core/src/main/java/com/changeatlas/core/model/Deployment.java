package com.changeatlas.core.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import java.time.Instant;
import java.util.Objects;

/**
 * What is deployed where. Breakage depends on deployed version, not main.
 */
@JsonInclude(Include.NON_NULL)
public record Deployment(
    String id,
    String serviceId,
    String environment,
    String artifactVersion,
    String commitSha,
    Instant deployedAt
) {
  public Deployment {
    Objects.requireNonNull(id, "id");
    Objects.requireNonNull(serviceId, "serviceId");
    Objects.requireNonNull(environment, "environment");
    Objects.requireNonNull(artifactVersion, "artifactVersion");
    Objects.requireNonNull(commitSha, "commitSha");
    Objects.requireNonNull(deployedAt, "deployedAt");
  }
}
