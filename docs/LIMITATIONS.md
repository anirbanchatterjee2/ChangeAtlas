# Limitations

Status: greenfield build

1. No enterprise repositories are accessible from this workspace; all fixtures are synthetic and labelled `SYNTHETIC_DEMONSTRATION`.
2. No Docker/PostgreSQL available locally; H2 PostgreSQL mode used for local/CI verification. Postgres runtime verification is a pre-deployment gate.
3. Gradle, MCP, GitHub/GitLab adapters, and runtime evidence adapters are out of MVP scope.
4. No LLM/API keys used; the product does not transmit source code externally.
5. Evaluation dataset is n=2 synthetic; precision/recall figures carry "not meaningful" confidence intervals.
6. SCIP-Java not yet integrated; JavaParser fallback is the implemented indexer for the vertical slice.
