package com.changeatlas.core.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import java.util.Objects;

/**
 * Location of evidence within a source file (file, optional line/symbol).
 */
@JsonInclude(Include.NON_NULL)
public record SourceLocation(
    String filePath,
    Integer line,
    String symbol,
    String snippet
) {
  public SourceLocation {
    Objects.requireNonNull(filePath, "filePath");
  }
}
