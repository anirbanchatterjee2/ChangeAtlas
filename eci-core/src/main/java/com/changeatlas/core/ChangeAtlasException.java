package com.changeatlas.core;

/**
 * Base exception for ChangeAtlas domain errors.
 */
public class ChangeAtlasException extends RuntimeException {
  public ChangeAtlasException(String message) { super(message); }
  public ChangeAtlasException(String message, Throwable cause) { super(message, cause); }
}
