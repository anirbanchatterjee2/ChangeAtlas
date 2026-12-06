package com.changeatlas.core.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import java.util.Objects;

/**
 * Base entity in the enterprise boundary graph. Every entity carries an access scope so that
 * permission-aware queries and row-level security stay possible from day one.
 */
@JsonInclude(Include.NON_NULL)
public record Entity(
    String id,                  // canonical id, e.g. "customer-service::customer-service"
    String type,                // REPOSITORY | SERVICE | API | KAFKA_TOPIC | SHARED_LIBRARY | ...
    String name,
    String repository,
    String environment,
    String accessScope,         // access group that guards this entity
    String owner
) {
  public Entity {
    Objects.requireNonNull(id, "id");
    Objects.requireNonNull(type, "type");
    Objects.requireNonNull(name, "name");
    Objects.requireNonNull(repository, "repository");
    Objects.requireNonNull(environment, "environment");
    Objects.requireNonNull(accessScope, "accessScope");
  }
}
