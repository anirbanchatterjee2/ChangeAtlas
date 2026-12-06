package com.changeatlas.core.graph;

import com.changeatlas.core.model.Edge;
import com.changeatlas.core.model.EdgeEvidence;
import com.changeatlas.core.model.EdgeRelationship;
import com.changeatlas.core.model.Entity;
import com.changeatlas.core.model.IndexCoverage;
import com.changeatlas.core.model.Snapshot;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Port: enterprise boundary graph store. Implementations backed by PostgreSQL (H2 in tests).
 * Kept separate from eci-graph so the analyzer depends only on the interface.
 */
public interface GraphStore {

  /** Upsert an entity. */
  void upsertEntity(Entity entity);

  /** Upsert an edge. */
  void upsertEdge(Edge edge);

  /** Append evidence for an edge. */
  void addEdgeEvidence(EdgeEvidence evidence);

  /** Upsert a snapshot. */
  void upsertSnapshot(Snapshot snapshot);

  /** Upsert index coverage. */
  void upsertIndexCoverage(IndexCoverage coverage);

  /** Find entities by type and optional repository/environment. */
  List<Entity> findEntities(String type, String repository, String environment);

  /** Find outgoing edges from a source entity in an environment. */
  List<Edge> findOutgoingEdges(String sourceEntityId, String environment);

  /** Find incoming edges to a target entity in an environment. */
  List<Edge> findIncomingEdges(String targetEntityId, String environment);

  /** Find edges by relationship type in an environment. */
  List<Edge> findEdgesByRelationship(EdgeRelationship relationship, String environment);

  /** Get evidence for an edge. */
  List<EdgeEvidence> getEdgeEvidence(String edgeId);

  /** Find entities whose accessScope the caller is allowed to see. */
  List<Entity> findEntitiesAccessible(Set<String> accessGroups, String type, String repository, String environment);

  Optional<Snapshot> getSnapshot(String repository, String commitSha, String environment);
}
