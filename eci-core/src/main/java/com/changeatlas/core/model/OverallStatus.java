package com.changeatlas.core.model;

/**
 * Overall PR status computed deterministically from findings + coverage.
 */
public enum OverallStatus {
  SAFE,
  REVIEW_REQUIRED,
  BLOCKING,
  UNVERIFIED
}
