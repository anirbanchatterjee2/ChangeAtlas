package com.changeatlas.indexer.java;

import java.util.List;
import java.util.Objects;

public record JavaMethod(
    String name,
    String signature,
    String returnType,
    List<String> parameterTypes,
    List<JavaAnnotation> annotations,
    Boolean isStatic,
    Boolean isPublic,
    String sourceFile,
    Integer line
) {
  public JavaMethod {
    Objects.requireNonNull(name, "name");
    Objects.requireNonNull(signature, "signature");
    Objects.requireNonNull(returnType, "returnType");
    Objects.requireNonNull(parameterTypes, "parameterTypes");
    Objects.requireNonNull(annotations, "annotations");
    Objects.requireNonNull(sourceFile, "sourceFile");
  }
}
