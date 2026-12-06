package com.changeatlas.contracts.openapi;

import java.util.Objects;

/**
 * Binding between a Java symbol (e.g. a DTO class) and an OpenAPI schema element.
 */
public record SymbolToSchemaBinding(
    String javaClass,
    String schemaName,
    String sourceFile,
    Integer line,
    BindingKind kind   // REQUEST_BODY, RESPONSE, PARAM
) {
  public SymbolToSchemaBinding {
    Objects.requireNonNull(javaClass, "javaClass");
    Objects.requireNonNull(schemaName, "schemaName");
    Objects.requireNonNull(sourceFile, "sourceFile");
    Objects.requireNonNull(kind, "kind");
  }
}
