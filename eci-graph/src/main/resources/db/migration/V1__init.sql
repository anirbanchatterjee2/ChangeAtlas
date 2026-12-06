CREATE TABLE IF NOT EXISTS entities (
  id VARCHAR PRIMARY KEY,
  type VARCHAR NOT NULL,
  name VARCHAR NOT NULL,
  repository VARCHAR NOT NULL,
  environment VARCHAR NOT NULL,
  access_scope VARCHAR NOT NULL,
  owner VARCHAR
);

CREATE TABLE IF NOT EXISTS edges (
  id VARCHAR PRIMARY KEY,
  source_entity_id VARCHAR NOT NULL,
  target_entity_id VARCHAR NOT NULL,
  relationship VARCHAR NOT NULL,
  environment VARCHAR NOT NULL,
  commit_sha VARCHAR NOT NULL,
  certainty VARCHAR NOT NULL,
  evidence_kinds JSON,
  last_observed TIMESTAMP,
  redacted BOOLEAN DEFAULT FALSE,
  redacted_reason VARCHAR
);

CREATE TABLE IF NOT EXISTS edge_evidence (
  id VARCHAR PRIMARY KEY,
  edge_id VARCHAR NOT NULL,
  evidence_kind VARCHAR NOT NULL,
  evidence_location VARCHAR,
  evidence_snippet VARCHAR,
  commit_sha VARCHAR NOT NULL,
  observed_at TIMESTAMP,
  observation_window_start TIMESTAMP,
  observation_window_end TIMESTAMP,
  source_ref VARCHAR
);

CREATE TABLE IF NOT EXISTS snapshots (
  id VARCHAR PRIMARY KEY,
  repository VARCHAR NOT NULL,
  commit_sha VARCHAR NOT NULL,
  environment VARCHAR NOT NULL,
  indexed_at TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS deployments (
  id VARCHAR PRIMARY KEY,
  service_id VARCHAR NOT NULL,
  environment VARCHAR NOT NULL,
  artifact_version VARCHAR NOT NULL,
  commit_sha VARCHAR NOT NULL,
  deployed_at TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS index_coverage (
  id VARCHAR PRIMARY KEY,
  repository VARCHAR NOT NULL,
  commit_sha VARCHAR NOT NULL,
  environment VARCHAR NOT NULL,
  indexer VARCHAR NOT NULL,
  build_succeeded BOOLEAN,
  symbol_resolution_rate DOUBLE,
  classes_indexed INTEGER,
  methods_indexed INTEGER,
  unresolved_config_count INTEGER
);
