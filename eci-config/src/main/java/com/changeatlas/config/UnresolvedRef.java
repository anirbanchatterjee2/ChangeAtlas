package com.changeatlas.config;

import java.util.Objects;

/**
 * A placeholder that could not be resolved; intentionally preserved, never guessed.
 */
public record UnresolvedRef(
    String placeholder,
    String sourceFile,
    Integer line,
    String defaultValue
) {
  public UnresolvedRef {
    Objects.requireNonNull(placeholder, "placeholder");
    Objects.requireNonNull(sourceFile, "sourceFile");
  }
}
