package com.changeatlas.config;

import java.util.Objects;

/**
 * Provenance for a single configuration source file.
 */
public record ConfigSource(
    String filePath,
    String fileType,   // yaml | properties
    String profile,
    String environment,
    Integer propertyCount
) {
  public ConfigSource {
    Objects.requireNonNull(filePath, "filePath");
    Objects.requireNonNull(fileType, "fileType");
    Objects.requireNonNull(environment, "environment");
  }
}
