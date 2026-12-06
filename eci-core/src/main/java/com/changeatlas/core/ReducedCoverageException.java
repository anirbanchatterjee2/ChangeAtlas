package com.changeatlas.core;

/**
 * Thrown when indexing coverage is reduced (build failed, partial resolution).
 * Callers must report reduced coverage rather than silently producing low-confidence data.
 */
public class ReducedCoverageException extends ChangeAtlasException {
  public ReducedCoverageException(String message) { super(message); }
  public ReducedCoverageException(String message, Throwable cause) { super(message, cause); }
}
