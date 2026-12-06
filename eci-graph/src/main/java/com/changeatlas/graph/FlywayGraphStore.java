package com.changeatlas.graph;

import com.changeatlas.core.model.*;
import com.changeatlas.core.graph.GraphStore;
import org.flywaydb.core.Flyway;
import java.sql.*;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * PostgreSQL-backed (H2 in tests) enterprise boundary graph store.
 * Every row carries access_scope so permission-aware queries and row-level security
 * stay possible from day one.
 */
public class FlywayGraphStore implements GraphStore {

  private final Connection connection;

  public FlywayGraphStore(String jdbcUrl, String username, String password) throws SQLException {
    connection = DriverManager.getConnection(jdbcUrl, username, password);
    Flyway.configure()
        .dataSource(jdbcUrl, username, password)
        .load()
        .migrate();
  }

  public FlywayGraphStore(Connection connection) throws SQLException {
    this.connection = connection;
  }

  @Override
  public void upsertEntity(Entity entity) {
    try (PreparedStatement ps = connection.prepareStatement(
        "INSERT INTO entities (id,type,name,repository,environment,access_scope,owner) " +
        "VALUES (?,?,?,?,?,?,?) " +
        "ON CONFLICT (id) DO UPDATE SET type=EXCLUDED.type,name=EXCLUDED.name," +
        "repository=EXCLUDED.repository,environment=EXCLUDED.environment," +
        "access_scope=EXCLUDED.access_scope,owner=EXCLUDED.owner")) {
      ps.setString(1, entity.id());
      ps.setString(2, entity.type());
      ps.setString(3, entity.name());
      ps.setString(4, entity.repository());
      ps.setString(5, entity.environment());
      ps.setString(6, entity.accessScope());
      ps.setString(7, entity.owner());
      ps.executeUpdate();
    } catch (SQLException e) {
      throw new RuntimeException("Failed to upsert entity " + entity.id(), e);
    }
  }

  @Override
  public void upsertEdge(Edge edge) {
    try (PreparedStatement ps = connection.prepareStatement(
        "INSERT INTO edges (id,source_entity_id,target_entity_id,relationship,environment," +
        "commit_sha,certainty,evidence_kinds,last_observed,redacted,redacted_reason) " +
        "VALUES (?,?,?,?,?,?,?,?,?,?,?) " +
        "ON CONFLICT (id) DO UPDATE SET source_entity_id=EXCLUDED.source_entity_id," +
        "target_entity_id=EXCLUDED.target_entity_id,relationship=EXCLUDED.relationship," +
        "environment=EXCLUDED.environment,commit_sha=EXCLUDED.commit_sha," +
        "certainty=EXCLUDED.certainty,evidence_kinds=EXCLUDED.evidence_kinds," +
        "last_observed=EXCLUDED.last_observed,redacted=EXCLUDED.redacted," +
        "redacted_reason=EXCLUDED.redacted_reason")) {
      ps.setString(1, edge.id());
      ps.setString(2, edge.sourceEntityId());
      ps.setString(3, edge.targetEntityId());
      ps.setString(4, edge.relationship().name());
      ps.setString(5, edge.environment());
      ps.setString(6, edge.commitSha());
      ps.setString(7, edge.certainty().name());
      ps.setString(8, toJson(edge.evidenceKinds()));
      ps.setTimestamp(9, edge.lastObserved() != null ? Timestamp.from(edge.lastObserved()) : null);
      ps.setBoolean(10, edge.redacted() != null && edge.redacted());
      ps.setString(11, edge.redactedReason());
      ps.executeUpdate();
    } catch (SQLException e) {
      throw new RuntimeException("Failed to upsert edge " + edge.id(), e);
    }
  }

  @Override
  public void addEdgeEvidence(EdgeEvidence evidence) {
    try (PreparedStatement ps = connection.prepareStatement(
        "INSERT INTO edge_evidence (id,edge_id,evidence_kind,evidence_location,evidence_snippet," +
        "commit_sha,observed_at,observation_window_start,observation_window_end,source) " +
        "VALUES (?,?,?,?,?,?,?,?,?,?)")) {
      ps.setString(1, evidence.id());
      ps.setString(2, evidence.edgeId());
      ps.setString(3, evidence.evidenceKind().name());
      ps.setString(4, evidence.evidenceLocation());
      ps.setString(5, evidence.evidenceSnippet());
      ps.setString(6, evidence.commitSha());
      ps.setTimestamp(7, evidence.observedAt() != null ? Timestamp.from(evidence.observedAt()) : null);
      ps.setTimestamp(8, evidence.observationWindowStart() != null
          ? Timestamp.from(evidence.observationWindowStart()) : null);
      ps.setTimestamp(9, evidence.observationWindowEnd() != null
          ? Timestamp.from(evidence.observationWindowEnd()) : null);
      ps.setString(10, evidence.source());
      ps.executeUpdate();
    } catch (SQLException e) {
      throw new RuntimeException("Failed to add edge evidence " + evidence.id(), e);
    }
  }

  @Override
  public void upsertSnapshot(Snapshot snapshot) {
    try (PreparedStatement ps = connection.prepareStatement(
        "INSERT INTO snapshots (id,repository,commit_sha,environment,indexed_at) " +
        "VALUES (?,?,?,?,?) ON CONFLICT (id) DO UPDATE SET " +
        "repository=EXCLUDED.repository,commit_sha=EXCLUDED.commit_sha," +
        "environment=EXCLUDED.environment,indexed_at=EXCLUDED.indexed_at")) {
      ps.setString(1, snapshot.id());
      ps.setString(2, snapshot.repository());
      ps.setString(3, snapshot.commitSha());
      ps.setString(4, snapshot.environment());
      ps.setTimestamp(5, Timestamp.from(snapshot.indexedAt()));
      ps.executeUpdate();
    } catch (SQLException e) {
      throw new RuntimeException("Failed to upsert snapshot " + snapshot.id(), e);
    }
  }

  @Override
  public void upsertIndexCoverage(IndexCoverage coverage) {
    try (PreparedStatement ps = connection.prepareStatement(
        "INSERT INTO index_coverage (id,repository,commit_sha,environment,indexer," +
        "build_succeeded,symbol_resolution_rate,classes_indexed,methods_indexed,unresolved_config_count) " +
        "VALUES (?,?,?,?,?,?,?,?,?,?) ON CONFLICT (id) DO UPDATE SET " +
        "repository=EXCLUDED.repository,commit_sha=EXCLUDED.commit_sha," +
        "environment=EXCLUDED.environment,indexer=EXCLUDED.indexer," +
        "build_succeeded=EXCLUDED.build_succeeded," +
        "symbol_resolution_rate=EXCLUDED.symbol_resolution_rate," +
        "classes_indexed=EXCLUDED.classes_indexed," +
        "methods_indexed=EXCLUDED.methods_indexed," +
        "unresolved_config_count=EXCLUDED.unresolved_config_count")) {
      ps.setString(1, coverage.id());
      ps.setString(2, coverage.repository());
      ps.setString(3, coverage.commitSha());
      ps.setString(4, coverage.environment());
      ps.setString(5, coverage.indexer().name());
      ps.setBoolean(6, coverage.buildSucceeded() != null && coverage.buildSucceeded());
      if (coverage.symbolResolutionRate() != null) ps.setDouble(7, coverage.symbolResolutionRate());
      else ps.setNull(7, Types.DOUBLE);
      if (coverage.classesIndexed() != null) ps.setInt(8, coverage.classesIndexed());
      else ps.setNull(8, Types.INTEGER);
      if (coverage.methodsIndexed() != null) ps.setInt(9, coverage.methodsIndexed());
      else ps.setNull(9, Types.INTEGER);
      if (coverage.unresolvedConfigCount() != null) ps.setInt(10, coverage.unresolvedConfigCount());
      else ps.setNull(10, Types.INTEGER);
      ps.executeUpdate();
    } catch (SQLException e) {
      throw new RuntimeException("Failed to upsert index coverage " + coverage.id(), e);
    }
  }

  @Override
  public List<Entity> findEntities(String type, String repository, String environment) {
    List<String> sql = new ArrayList<>(List.of(
        "SELECT id,type,name,repository,environment,access_scope,owner FROM entities WHERE 1=1"));
    List<Object> params = new ArrayList<>();
    if (type != null) { sql.add("AND type=?"); params.add(type); }
    if (repository != null) { sql.add("AND repository=?"); params.add(repository); }
    if (environment != null) { sql.add("AND environment=?"); params.add(environment); }
    return queryEntities(String.join(" ", sql), params);
  }

  @Override
  public List<Entity> findEntitiesAccessible(Set<String> accessGroups, String type,
                                             String repository, String environment) {
    if (accessGroups == null || accessGroups.isEmpty()) return List.of();
    StringBuilder placeholders = new StringBuilder();
    boolean first = true;
    for (String g : accessGroups) {
      if (!first) placeholders.append(",");
      placeholders.append("?");
      first = false;
    }
    List<String> sql = new ArrayList<>(List.of(
        "SELECT id,type,name,repository,environment,access_scope,owner FROM entities WHERE 1=1 " +
        "AND access_scope IN (" + placeholders + ")"));
    List<Object> params = new ArrayList<>(accessGroups);
    if (type != null) { sql.add("AND type=?"); params.add(type); }
    if (repository != null) { sql.add("AND repository=?"); params.add(repository); }
    if (environment != null) { sql.add("AND environment=?"); params.add(environment); }
    return queryEntities(String.join(" ", sql), params);
  }

  @Override
  public List<Edge> findOutgoingEdges(String sourceEntityId, String environment) {
    String sql = "SELECT id,source_entity_id,target_entity_id,relationship,environment,commit_sha," +
        "certainty,evidence_kinds,last_observed,redacted,redacted_reason FROM edges " +
        "WHERE source_entity_id=? AND environment=?";
    return queryEdges(sql, List.of(sourceEntityId, environment));
  }

  @Override
  public List<Edge> findIncomingEdges(String targetEntityId, String environment) {
    String sql = "SELECT id,source_entity_id,target_entity_id,relationship,environment,commit_sha," +
        "certainty,evidence_kinds,last_observed,redacted,redacted_reason FROM edges " +
        "WHERE target_entity_id=? AND environment=?";
    return queryEdges(sql, List.of(targetEntityId, environment));
  }

  @Override
  public List<Edge> findEdgesByRelationship(EdgeRelationship relationship, String environment) {
    String sql = "SELECT id,source_entity_id,target_entity_id,relationship,environment,commit_sha," +
        "certainty,evidence_kinds,last_observed,redacted,redacted_reason FROM edges " +
        "WHERE relationship=? AND environment=?";
    return queryEdges(sql, List.of(relationship.name(), environment));
  }

  @Override
  public List<EdgeEvidence> getEdgeEvidence(String edgeId) {
    List<String> sql = new ArrayList<>(List.of(
        "SELECT id,edge_id,evidence_kind,evidence_location,evidence_snippet,commit_sha," +
        "observed_at,observation_window_start,observation_window_end,source FROM edge_evidence " +
        "WHERE edge_id=?"));
    List<EdgeEvidence> out = new ArrayList<>();
    try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
      ps.setString(1, edgeId);
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          out.add(readEdgeEvidence(rs));
        }
      }
    } catch (SQLException e) {
      throw new RuntimeException("Failed to read edge evidence " + edgeId, e);
    }
    return out;
  }

  @Override
  public Optional<Snapshot> getSnapshot(String repository, String commitSha, String environment) {
    try (PreparedStatement ps = connection.prepareStatement(
        "SELECT id,repository,commit_sha,environment,indexed_at FROM snapshots " +
        "WHERE repository=? AND commit_sha=? AND environment=?")) {
      ps.setString(1, repository);
      ps.setString(2, commitSha);
      ps.setString(3, environment);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) return Optional.of(readSnapshot(rs));
      }
    } catch (SQLException e) {
      throw new RuntimeException("Failed to read snapshot", e);
    }
    return Optional.empty();
  }

  /* ---------- helpers ---------- */

  private List<Entity> queryEntities(String sql, List<Object> params) {
    List<Entity> out = new ArrayList<>();
    try (PreparedStatement ps = connection.prepareStatement(sql)) {
      for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) out.add(readEntity(rs));
      }
    } catch (SQLException e) {
      throw new RuntimeException("Failed to query entities", e);
    }
    return out;
  }

  private List<Edge> queryEdges(String sql, List<Object> params) {
    List<Edge> out = new ArrayList<>();
    try (PreparedStatement ps = connection.prepareStatement(sql)) {
      for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) out.add(readEdge(rs));
      }
    } catch (SQLException e) {
      throw new RuntimeException("Failed to query edges", e);
    }
    return out;
  }

  private Entity readEntity(ResultSet rs) throws SQLException {
    return new Entity(rs.getString("id"), rs.getString("type"), rs.getString("name"),
        rs.getString("repository"), rs.getString("environment"),
        rs.getString("access_scope"), rs.getString("owner"));
  }

  private Edge readEdge(ResultSet rs) throws SQLException {
    List<String> kinds = fromJson(rs.getString("evidence_kinds"));
    Timestamp lo = rs.getTimestamp("last_observed");
    Instant lastObserved = lo != null ? lo.toInstant() : null;
    return new Edge(rs.getString("id"), rs.getString("source_entity_id"),
        rs.getString("target_entity_id"), EdgeRelationship.valueOf(rs.getString("relationship")),
        rs.getString("environment"), rs.getString("commit_sha"),
        RelationshipCertainty.valueOf(rs.getString("certainty")),
        kinds, lastObserved, rs.getBoolean("redacted"), rs.getString("redacted_reason"));
  }

  private EdgeEvidence readEdgeEvidence(ResultSet rs) throws SQLException {
    Timestamp oa = rs.getTimestamp("observed_at");
    Timestamp ows = rs.getTimestamp("observation_window_start");
    Timestamp owe = rs.getTimestamp("observation_window_end");
    return new EdgeEvidence(rs.getString("id"), rs.getString("edge_id"),
        EvidenceKind.valueOf(rs.getString("evidence_kind")),
        rs.getString("evidence_location"), rs.getString("evidence_snippet"),
        rs.getString("commit_sha"),
        oa != null ? oa.toInstant() : null,
        ows != null ? ows.toInstant() : null,
        owe != null ? owe.toInstant() : null,
        rs.getString("source"));
  }

  private Snapshot readSnapshot(ResultSet rs) throws SQLException {
    return new Snapshot(rs.getString("id"), rs.getString("repository"), rs.getString("commit_sha"),
        rs.getString("environment"), rs.getTimestamp("indexed_at").toInstant());
  }

  private String toJson(List<String> list) {
    if (list == null || list.isEmpty()) return "[]";
    StringBuilder sb = new StringBuilder("[");
    for (int i = 0; i < list.size(); i++) {
      if (i > 0) sb.append(",");
      sb.append('"').append(list.get(i)).append('"');
    }
    sb.append(']');
    return sb.toString();
  }

  @SuppressWarnings("unchecked")
  private List<String> fromJson(String json) {
    if (json == null || json.isEmpty() || json.equals("[]")) return List.of();
    // minimal JSON array parse
    List<String> out = new ArrayList<>();
    String inner = json.trim();
    if (inner.startsWith("[") && inner.endsWith("]")) inner = inner.substring(1, inner.length() - 1);
    for (String tok : inner.split(",")) {
      String t = tok.trim().replaceAll("^\"|\"$", "");
      if (!t.isEmpty()) out.add(t);
    }
    return out;
  }

  public void close() throws SQLException {
    connection.close();
  }
}
