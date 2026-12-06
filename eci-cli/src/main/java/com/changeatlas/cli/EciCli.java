package com.changeatlas.cli;

import com.changeatlas.core.model.*;
import com.changeatlas.core.graph.GraphStore;
import com.changeatlas.graph.FlywayGraphStore;
import com.changeatlas.impact.ChangeAnalyzer;
import picocli.CommandLine;
import java.io.*;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.Callable;

/**
 * CLI entry point:
 *   eci analyze --base main --head feature/customer-change [--repo customer-service] [--env PROD]
 */
@CommandLine.Command(name = "eci", mixinStandardHelpOptions = true, version = "eci 0.1.0",
    description = "Enterprise Change Impact Analyzer")
public class EciCli implements Callable<Integer> {

  @CommandLine.Parameters(index = "0", description = "subcommand: analyze")
  private String subcommand;

  @CommandLine.Command(name = "analyze", description = "Analyze a git change and produce an impact report")
  static class Analyze implements Callable<Integer> {
    @CommandLine.Option(names = {"--base"}, required = true, description = "base commit/branch")
    String base;
    @CommandLine.Option(names = {"--head"}, required = true, description = "head commit/branch")
    String head;
    @CommandLine.Option(names = {"--repo"}, defaultValue = ".", description = "repository path")
    Path repo;
    @CommandLine.Option(names = {"--env"}, defaultValue = "PROD", description = "target environment")
    String environment;
    @CommandLine.Option(names = {"--output-md"}, description = "write Markdown report to file")
    Path outputMd;
    @CommandLine.Option(names = {"--output-json"}, description = "write JSON report to file")
    Path outputJson;

    @Override
    public Integer call() throws Exception {
      GraphStore graph = buildDemoGraph(environment);

      GitDiffReader reader = new GitDiffReader(repo.toAbsolutePath());
      GitDiffReader.GitDiff diff = reader.diff(base, head);

      ChangeAnalyzer analyzer = new ChangeAnalyzer(graph, environment);
      String repoName = repo.toAbsolutePath().getFileName() != null
          ? repo.toAbsolutePath().getFileName().toString()
          : "working-repo";
      ImpactReport report = analyzer.analyze(
          repoName, base, head, diff.files(), diff.symbols());

      MarkdownReportWriter md = new MarkdownReportWriter();
      String markdown = md.write(report);
      System.out.print(markdown);

      if (outputMd != null) {
        Files.createDirectories(outputMd.getParent());
        Files.writeString(outputMd, markdown);
      }

      JsonReportWriter json = new JsonReportWriter();
      if (outputJson != null) {
        json.writeToFile(report, outputJson);
        System.out.println("\nJSON report written to " + outputJson);
      } else {
        System.out.println("\n--- JSON ---\n" + json.write(report));
      }

      ((FlywayGraphStore) graph).close();
      return report.overallStatus() == OverallStatus.BLOCKING ? 1 : 0;
    }
  }

  @Override
  public Integer call() throws Exception {
    if (subcommand == null) {
      System.out.println("Usage: eci analyze --base <base> --head <head>");
      return 1;
    }
    return 0;
  }

  public static void main(String[] args) throws Exception {
    int rc = new CommandLine(new EciCli()).execute(args);
    System.exit(rc);
  }

  /* ---------- demo fixture graph (vertical slice) ---------- */

  private static GraphStore buildDemoGraph(String environment) throws Exception {
    FlywayGraphStore g = new FlywayGraphStore(
        "jdbc:h2:mem:eci;MODE=PostgreSQL;DB_CLOSE_DELAY=-1", "sa", "");

    // Services
    g.upsertEntity(new Entity("customer-service::customer-service", "SERVICE", "customer-service",
        "customer-service", environment, "payments-platform", "team-payments"));
    g.upsertEntity(new Entity("loan-service::loan-service", "SERVICE", "loan-service",
        "loan-service", environment, "lending-platform", "team-lending"));
    g.upsertEntity(new Entity("customer-analytics::customer-analytics", "SERVICE", "customer-analytics",
        "customer-analytics", environment, "insights-platform", "team-insights"));
    g.upsertEntity(new Entity("shared-customer-model::shared-customer-model", "SHARED_LIBRARY",
        "shared-customer-model", "shared-customer-model", environment, "payments-platform", "team-payments"));

    // Classes (changed symbols live here)
    g.upsertEntity(new Entity("customer-service::CustomerData", "CLASS", "CustomerData",
        "customer-service", environment, "payments-platform", "team-payments"));
    g.upsertEntity(new Entity("loan-service::CustomerClient", "CLASS", "CustomerClient",
        "loan-service", environment, "lending-platform", "team-lending"));

    // CONTAINS: service -> class
    g.upsertEdge(new Edge("e1", "customer-service::customer-service", "customer-service::CustomerData",
        EdgeRelationship.CONTAINS, environment, "HEAD", RelationshipCertainty.CONFIRMED,
        List.of("COMPILE_SYMBOL_RESOLVED"), null, false, null));

    // REST_CONSUMER: loan-service consumes customer-service API (Feign + OpenAPI bound)
    g.upsertEdge(new Edge("e2", "loan-service::loan-service", "customer-service::customer-service",
        EdgeRelationship.REST_CONSUMER, environment, "HEAD", RelationshipCertainty.CONFIRMED,
        List.of("CONFIGURATION_INFERRED", "CONTRACT_DECLARED"), null, false, null));
    g.addEdgeEvidence(new EdgeEvidence("ev1", "e2", EvidenceKind.CONFIGURATION_INFERRED,
        "src/main/java/loan-service/CustomerClient.java", "@FeignClient(name=\"customer-service\")",
        "HEAD", Instant.now(), null, null, "static-analysis"));

    // CONSUMES_EVENT: customer-analytics consumes customer.events (contract-linked, own DTO copy)
    g.upsertEdge(new Edge("e3", "customer-analytics::customer-analytics", "customer-service::customer-service",
        EdgeRelationship.CONSUMES_EVENT, environment, "HEAD", RelationshipCertainty.POSSIBLE,
        List.of("CONFIGURATION_INFERRED"), null, false, null));
    g.addEdgeEvidence(new EdgeEvidence("ev2", "e3", EvidenceKind.CONFIGURATION_INFERRED,
        "src/main/java/customer-analytics/AnalyticsConsumer.java", "@KafkaListener(topics=\"customer.events\")",
        "HEAD", Instant.now(), null, null, "static-analysis"));

    // USES_LIBRARY: customer-service uses shared-customer-model
    g.upsertEdge(new Edge("e4", "customer-service::customer-service", "shared-customer-model::shared-customer-model",
        EdgeRelationship.USES_LIBRARY, environment, "HEAD", RelationshipCertainty.CONFIRMED,
        List.of("COMPILE_SYMBOL_RESOLVED"), null, false, null));

    // Coverage
    g.upsertIndexCoverage(new IndexCoverage(
        "customer-service::" + environment, "customer-service", "HEAD", environment,
        com.changeatlas.core.model.IndexerType.JAVAPARSER, true, 0.55, 12, 45, 0));

    return g;
  }
}
