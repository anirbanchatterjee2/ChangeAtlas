package com.changeatlas.cli;

import com.changeatlas.core.model.*;
import java.util.*;

/**
 * Renders an ImpactReport as human-readable Markdown (the PR report format).
 */
public class MarkdownReportWriter {

  public String write(ImpactReport report) {
    StringBuilder sb = new StringBuilder();
    sb.append("# Enterprise Change Impact Report\n\n");

    sb.append("## Change Summary\n\n");
    sb.append("Repository: ").append(report.repository()).append("\n");
    sb.append("Base commit: ").append(report.baseCommit()).append("\n");
    sb.append("Head commit: ").append(report.headCommit()).append("\n\n");

    sb.append("Modified:\n");
    if (report.modifiedFiles().isEmpty()) sb.append("  (none detected)\n");
    for (String f : report.modifiedFiles()) sb.append("  - ").append(f).append("\n");
    sb.append("\nChange:\n  ").append(report.changeSummary()).append("\n\n");

    sb.append("## Direct Dependencies\n\n");
    if (report.directDependencies().isEmpty()) {
      sb.append("  None identified from the indexed graph.\n\n");
    } else {
      int i = 1;
      for (Finding f : report.directDependencies()) {
        String name = "REDACTED".equals(f.targetName()) ? "REDACTED" : f.targetName();
        sb.append(i++).append(". ").append(name).append("\n");
        sb.append("   Evidence: ").append(f.evidenceKind()).append("\n");
        sb.append("   Tier/Certainty: ").append(f.certainty()).append("\n");
        if (f.redactedReason() != null) {
          sb.append("   Access: REDACTED - ").append(f.redactedReason()).append("\n");
        }
        sb.append("   Compatibility: ").append(f.compatibilityVerdict()).append("\n\n");
      }
    }

    sb.append("## Potential Downstream Impact\n\n");
    sb.append("Applications potentially affected: ").append(report.applicationsPotentiallyAffected()).append("\n");
    sb.append("Repositories potentially affected: ").append(report.repositoriesPotentiallyAffected()).append("\n\n");

    sb.append("## Compatibility Assessment\n\n");
    sb.append("REST: ").append(verdictLine(report.restCompatibility())).append("\n");
    sb.append("Kafka: ").append(verdictLine(report.kafkaCompatibility())).append("\n");
    sb.append("Shared libraries: ").append(verdictLine(report.sharedLibraryCompatibility())).append("\n\n");

    sb.append("## Recommended Validation\n\n");
    if (report.recommendedValidation().isEmpty()) {
      sb.append("  No specific recommendations.\n\n");
    } else {
      int i = 1;
      for (String r : report.recommendedValidation()) sb.append(i++).append(". ").append(r).append("\n");
      sb.append("\n");
    }

    sb.append("## Evidence Gaps\n\n");
    if (report.evidenceGaps().isEmpty()) {
      sb.append("  None.\n\n");
    } else {
      int i = 1;
      for (String g : report.evidenceGaps()) sb.append(i++).append(". ").append(g).append("\n");
      sb.append("\n");
    }

    sb.append("## Coverage\n\n");
    sb.append("Indexer: ").append(report.coverage().indexer()).append("\n");
    sb.append("Build succeeded: ").append(report.coverage().buildSucceeded()).append("\n");
    sb.append("Symbol resolution rate: ").append(report.coverage().symbolResolutionRate()).append("\n");
    sb.append("Classes indexed: ").append(report.coverage().classesIndexed()).append("\n");
    sb.append("Unresolved config count: ").append(report.coverage().unresolvedConfigCount()).append("\n");
    sb.append("Note: ").append(report.coverage().note()).append("\n\n");

    sb.append("## Overall Status\n\n");
    sb.append(report.overallStatus()).append("\n");

    return sb.toString();
  }

  private String verdictLine(CompatibilityVerdict v) {
    return v == null ? "UNVERIFIED - no policy inspected" : v + " - verify against configured compatibility policy";
  }
}
