package com.changeatlas.core.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * The machine-readable impact report produced by the analyzer.
 */
@JsonInclude(Include.NON_NULL)
public record ImpactReport(
    String reportId,
    String repository,
    String baseCommit,
    String headCommit,
    Instant generatedAt,
    String changeSummary,
    ChangeType changeType,
    List<String> modifiedFiles,
    List<String> changedSymbols,
    List<Finding> directDependencies,
    List<Finding> downstreamImpact,
    List<Finding> relatedTests,
    Integer applicationsPotentiallyAffected,
    Integer repositoriesPotentiallyAffected,
    CompatibilityVerdict restCompatibility,
    CompatibilityVerdict kafkaCompatibility,
    CompatibilityVerdict sharedLibraryCompatibility,
    List<String> recommendedValidation,
    List<String> evidenceGaps,
    OverallStatus overallStatus,
    CoverageReport coverage
) {
  public ImpactReport {
    Objects.requireNonNull(reportId, "reportId");
    Objects.requireNonNull(repository, "repository");
    Objects.requireNonNull(baseCommit, "baseCommit");
    Objects.requireNonNull(headCommit, "headCommit");
    Objects.requireNonNull(generatedAt, "generatedAt");
    Objects.requireNonNull(changeType, "changeType");
    Objects.requireNonNull(modifiedFiles, "modifiedFiles");
    Objects.requireNonNull(changedSymbols, "changedSymbols");
    Objects.requireNonNull(directDependencies, "directDependencies");
    Objects.requireNonNull(downstreamImpact, "downstreamImpact");
    Objects.requireNonNull(relatedTests, "relatedTests");
    Objects.requireNonNull(recommendedValidation, "recommendedValidation");
    Objects.requireNonNull(evidenceGaps, "evidenceGaps");
    Objects.requireNonNull(overallStatus, "overallStatus");
    Objects.requireNonNull(coverage, "coverage");
  }
}
