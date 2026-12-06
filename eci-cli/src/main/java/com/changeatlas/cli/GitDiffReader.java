package com.changeatlas.cli;

import com.changeatlas.core.model.*;
import com.changeatlas.core.graph.GraphStore;
import com.changeatlas.graph.FlywayGraphStore;
import com.changeatlas.impact.ChangeAnalyzer;
import com.changeatlas.indexer.java.JavaIndexer;
import com.changeatlas.indexer.java.JavaIndexResult;
import com.changeatlas.indexer.java.JavaIndexer;
import com.changeatlas.indexer.java.JavaIndexResult;
import java.io.*;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Reads a git diff between two refs and returns changed files + changed symbols.
 */
public class GitDiffReader {

  private final Path repo;

  public GitDiffReader(Path repo) {
    this.repo = repo;
  }

  public GitDiff diff(String base, String head) {
    List<String> files = runGit("diff", "--name-only", base, head);
    List<String> symbols = new ArrayList<>();
    for (String f : files) {
      if (f.endsWith(".java")) {
        Path file = repo.resolve(f);
        if (Files.exists(file)) {
          JavaIndexer indexer = new JavaIndexer();
          JavaIndexResult result = indexer.index(
              file.getParent().toAbsolutePath(), "working", "HEAD", "LOCAL");
          for (var cls : result.classes()) {
            for (var m : cls.methods()) symbols.add(m.name());
            symbols.add(cls.simpleName());
          }
        }
      }
    }
    return new GitDiff(files, symbols);
  }

  public record GitDiff(List<String> files, List<String> symbols) {}

  private List<String> runGit(String... args) {
    try {
      ProcessBuilder pb = new ProcessBuilder();
      pb.command(Stream.concat(List.of("git").stream(), Arrays.stream(args)).toArray(String[]::new));
      pb.directory(repo.toFile());
      pb.redirectErrorStream(true);
      Process p = pb.start();
      String output = readAll(p.getInputStream());
      int code = p.waitFor();
      if (code != 0) {
        System.err.println("WARNING: git command failed (code " + code + "): " + String.join(" ", args));
        return List.of();
      }
      return Arrays.stream(output.split("\r?\n"))
          .map(String::trim)
          .filter(s -> !s.isEmpty())
          .collect(Collectors.toList());
    } catch (Exception e) {
      System.err.println("WARNING: unable to run git: " + e.getMessage());
      return List.of();
    }
  }

  private String readAll(InputStream is) throws IOException {
    StringBuilder sb = new StringBuilder();
    int b;
    while ((b = is.read()) != -1) sb.append((char) b);
    return sb.toString();
  }
}
