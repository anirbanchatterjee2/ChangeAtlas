package com.changeatlas.indexer.java;

import java.util.List;
import java.util.Objects;

public record JavaField(
    String name,
    String type,
    List<JavaAnnotation> annotations,
    Boolean isStatic,
    String sourceFile,
    Integer line
) {
  public JavaField {
    Objects.requireNonNull(name, "name");
    Objects.requireNonNull(type, "type");
    Objects.requireNonNull(annotations, "annotations");
    Objects.requireNonNull(sourceFile, "sourceFile");
  }
}
