package com.changeatlas.indexer.java;

import java.util.List;
import java.util.Objects;

public record JavaClass(
    String fullyQualifiedName,
    String simpleName,
    String packageName,
    ClassKind kind,
    String superclass,
    List<String> implementedInterfaces,
    List<JavaField> fields,
    List<JavaMethod> methods,
    List<String> imports,
    List<JavaAnnotation> annotations,
    String sourceFile
) {
  public JavaClass {
    Objects.requireNonNull(fullyQualifiedName, "fullyQualifiedName");
    Objects.requireNonNull(kind, "kind");
    Objects.requireNonNull(implementedInterfaces, "implementedInterfaces");
    Objects.requireNonNull(fields, "fields");
    Objects.requireNonNull(methods, "methods");
    Objects.requireNonNull(imports, "imports");
    Objects.requireNonNull(annotations, "annotations");
    Objects.requireNonNull(sourceFile, "sourceFile");
  }
}
