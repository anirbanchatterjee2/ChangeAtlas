package com.changeatlas.impact;

import com.changeatlas.core.model.*;
import com.changeatlas.core.graph.GraphStore;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Change impact analysis: given a git diff, identify changed symbols, trace consumers,
 * assess compatibility, and produce an evidence-backed impact report.
 */
public class ChangeAnalyzer {

  private final GraphStore graph;
  private final String environment;

  public ChangeAnalyzer(GraphStore graph, String environment) {
    this.graph = graph;
    this.environment = environment;
  }

  public ImpactReport analyze(String repository, String baseCommit, String headCommit,
                              List<String> changedFiles, List<String> changedSymbols) {
    String reportId = UUID.randomUUID().toString();

    // 1. Classify the change
    ChangeType changeType = classify(changedFiles, changedSymbols);
    String changeSummary = summarize(changeType, changedFiles, changedSymbols);

    // 2. Find entities corresponding to changed symbols
    List<Entity> changedEntities = new ArrayList<>();
    for (String symbol : changedSymbols) {
      List<Entity> found = graph.findEntities("CLASS", repository, environment);
      for (Entity e : found) {
        if (e.name().equals(symbol) || e.id().endsWith("::" + symbol)) {
          changedEntities.add(e);
        }
      }
    }

    // 3. Trace consumers:
    //    - Direct dependencies: outgoing edges from changed entities (what they depend on)
    //    - Downstream impact: incoming edges to changed entities / owner services (who depends on them)
    Set<String> ownerServices = new LinkedHashSet<>();
    for (Entity ce : changedEntities) {
      List<Entity> containers = graph.findEntities("SERVICE", repository, environment);
      for (Entity s : containers) {
        ownerServices.add(s.id());
      }
    }
    // Also treat the changed repo's own service as an owner
    List<Entity> repoServices = graph.findEntities("SERVICE", repository, environment);
    for (Entity s : repoServices) ownerServices.add(s.id());

    List<Finding> directDependencies = new ArrayList<>();
    List<Finding> downstreamImpact = new ArrayList<>();
    List<String> evidenceGaps = new ArrayList<>();
    List<String> recommendedValidation = new ArrayList<>();

    for (String owner : ownerServices) {
      // Outgoing: what this service depends on (exclude containment edges)
      for (Edge edge : graph.findOutgoingEdges(owner, environment)) {
        if (edge.relationship() == EdgeRelationship.CONTAINS) continue;
        directDependencies.add(findingFromEdge(edge, changeType, environment));
      }
      // Incoming: who depends on this service (downstream consumers)
      for (Edge edge : graph.findIncomingEdges(owner, environment)) {
        Entity source = findEntityById(edge.sourceEntityId());
        downstreamImpact.add(new Finding(
            edge.sourceEntityId(),
            source != null ? source.type() : "UNKNOWN",
            source != null ? source.name() : edge.sourceEntityId(),
            edge.relationship(),
            edge.certainty(),
            EvidenceKind.CONFIGURATION_INFERRED,
            null, null, edge.commitSha(), environment,
            assessCompatibility(changeType, edge),
            true,
            List.of(), null));
      }
    }

    // If no graph edges exist yet, report honestly with coverage gap
    if (directDependencies.isEmpty() && downstreamImpact.isEmpty()) {
      evidenceGaps.add("No indexed dependency edges found for " + repository + " in " + environment);
      recommendedValidation.add("Index upstream/downstream repositories before relying on impact results");
    } else {
      recommendedValidation.add("Execute contract tests for direct consumers");
      recommendedValidation.add("Verify schema compatibility for changed contracts");
    }

    // 4. Coverage report
    CoverageReport coverage = new CoverageReport(
        repository, headCommit, environment,
        com.changeatlas.core.model.IndexerType.JAVAPARSER,
        true, 0.55, changedSymbols.size(), 0,
        evidenceGaps.size(),
        List.of(),
        "Symbol-level change tracking is heuristic (JavaParser). Edges reflect indexed snapshots."
    );

    // 5. Overall status
    OverallStatus status = computeStatus(directDependencies, downstreamImpact, coverage);

    Set<String> downstreamRepos = downstreamImpact.stream()
        .map(f -> f.targetEntityId().contains("::") ? f.targetEntityId().split("::")[0] : f.targetEntityId())
        .collect(Collectors.toSet());

    return new ImpactReport(
        reportId, repository, baseCommit, headCommit, Instant.now(),
        changeSummary, changeType, changedFiles, changedSymbols,
        directDependencies, downstreamImpact, List.of(),
        downstreamImpact.size(), downstreamRepos.size(),
        CompatibilityVerdict.UNVERIFIED, CompatibilityVerdict.UNVERIFIED,
        CompatibilityVerdict.UNVERIFIED,
        recommendedValidation, evidenceGaps, status, coverage
    );
  }

  private ChangeType classify(List<String> changedFiles, List<String> changedSymbols) {
    boolean dto = changedFiles.stream().anyMatch(f -> f.contains("DTO") || f.endsWith("Data.java"));
    boolean iface = changedFiles.stream().anyMatch(f -> f.endsWith(".java")
        && changedSymbols.stream().anyMatch(s -> s.contains("interface")));
    boolean rest = changedFiles.stream().anyMatch(f -> f.contains("openapi") || f.contains("OpenApi"));
    boolean kafka = changedFiles.stream().anyMatch(f -> f.contains("Kafka") || f.contains("kafka"));
    if (dto) return ChangeType.DTO_CHANGE;
    if (iface) return ChangeType.INTERFACE_CHANGE;
    if (rest) return ChangeType.REST_API_CHANGE;
    if (kafka) return ChangeType.KAFKA_SCHEMA_CHANGE;
    return ChangeType.OTHER;
  }

  private String summarize(ChangeType ct, List<String> files, List<String> symbols) {
    return ct + " in " + files.size() + " file(s); changed symbols: "
        + (symbols.isEmpty() ? "none detected" : String.join(", ", symbols));
  }

  private CompatibilityVerdict assessCompatibility(ChangeType changeType, Edge edge) {
    // No policy inspected yet -> UNVERIFIED per the honesty rule
    return CompatibilityVerdict.UNVERIFIED;
  }

  private Finding findingFromEdge(Edge edge, ChangeType changeType, String environment) {
    if (edge.redacted() != null && edge.redacted()) {
      return new Finding(
          edge.targetEntityId(), "SERVICE", "REDACTED", edge.relationship(),
          RelationshipCertainty.POSSIBLE, EvidenceKind.CONFIGURATION_INFERRED,
          null, null, edge.commitSha(), environment, CompatibilityVerdict.UNVERIFIED,
          false, List.of("ACCESS_RESTRICTED"), edge.redactedReason());
    }
    Entity target = findEntityById(edge.targetEntityId());
    return new Finding(
        edge.targetEntityId(),
        target != null ? target.type() : "UNKNOWN",
        target != null ? target.name() : edge.targetEntityId(),
        edge.relationship(),
        edge.certainty(),
        EvidenceKind.CONFIGURATION_INFERRED,
        null, null, edge.commitSha(), environment,
        assessCompatibility(changeType, edge),
        true,
        List.of(), null);
  }

  private OverallStatus computeStatus(List<Finding> direct, List<Finding> downstream,
                                      CoverageReport coverage) {
    boolean anyBreaking = direct.stream().anyMatch(f -> f.compatibilityVerdict() == CompatibilityVerdict.BREAKING)
        || downstream.stream().anyMatch(f -> f.compatibilityVerdict() == CompatibilityVerdict.BREAKING);
    if (anyBreaking) return OverallStatus.BLOCKING;
    boolean anyPotential = direct.stream().anyMatch(f -> f.compatibilityVerdict() == CompatibilityVerdict.POTENTIALLY_BREAKING)
        || downstream.stream().anyMatch(f -> f.compatibilityVerdict() == CompatibilityVerdict.POTENTIALLY_BREAKING);
    if (anyPotential) return OverallStatus.REVIEW_REQUIRED;
    if (coverage.unresolvedConfigCount() != null && coverage.unresolvedConfigCount() > 0)
      return OverallStatus.REVIEW_REQUIRED;
    return OverallStatus.SAFE;
  }

  private Entity findEntityById(String id) {
    // GraphStore has no get-by-id; scan all entities of any type
    List<Entity> all = graph.findEntities(null, null, null);
    return all.stream().filter(e -> e.id().equals(id)).findFirst().orElse(null);
  }
}
