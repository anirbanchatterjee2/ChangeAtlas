package com.changeatlas.indexer.java;

import java.util.Objects;

public record JavaAnnotation(
    String fullyQualifiedName,
    String simpleName,
    String sourceFile,
    Integer line
) {
  public JavaAnnotation {
    Objects.requireNonNull(fullyQualifiedName, "fullyQualifiedName");
    Objects.requireNonNull(simpleName, "simpleName");
    Objects.requireNonNull(sourceFile, "sourceFile");
  }
}
