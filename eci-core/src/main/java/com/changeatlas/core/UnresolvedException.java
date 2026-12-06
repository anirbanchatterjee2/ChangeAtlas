package com.changeatlas.core;

/**
 * Thrown when an entity or relationship could not be resolved and must not be guessed.
 */
public class UnresolvedException extends ChangeAtlasException {
  public UnresolvedException(String message) { super(message); }
  public UnresolvedException(String message, Throwable cause) { super(message, cause); }
}
