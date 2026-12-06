package com.changeatlas.core.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import java.util.List;
import java.util.Objects;

/**
 * A single finding in an impact report: an affected component with evidence.
 */
@JsonInclude(Include.NON_NULL)
public record Finding(
    String targetEntityId,
    String targetEntityType,
    String targetName,
    EdgeRelationship relationship,
    RelationshipCertainty certainty,
    EvidenceKind evidenceKind,
    String evidenceLocation,
    String evidenceSnippet,
    String commitSha,
    String environment,
    CompatibilityVerdict compatibilityVerdict,
    Boolean compatibilityChecked,
    List<String> evidenceGaps,
    String redactedReason
) {
  public Finding {
    Objects.requireNonNull(targetEntityId, "targetEntityId");
    Objects.requireNonNull(targetEntityType, "targetEntityType");
    Objects.requireNonNull(relationship, "relationship");
    Objects.requireNonNull(certainty, "certainty");
    Objects.requireNonNull(evidenceKind, "evidenceKind");
    Objects.requireNonNull(evidenceGaps, "evidenceGaps");
  }
}
