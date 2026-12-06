package com.changeatlas.config;

import org.yaml.snakeyaml.Yaml;
import com.changeatlas.core.model.IndexCoverage;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Spring configuration resolution engine.
 *
 * <p>Discovers application.yml / application.properties and profile-specific variants,
 * flattens them to key->value, resolves ${placeholder} references (with defaults and
 * nested resolution), preserves unresolved references (never guesses), and reports
 * source provenance per environment.
 */
public class ConfigurationResolver {

  private static final Pattern PLACEHOLDER = Pattern.compile("\\$\\{([^}]+)\\}");
  private final Path configDir;
  private final String environment;
  private final List<String> profiles;

  public ConfigurationResolver(Path configDir, String environment, List<String> profiles) {
    this.configDir = configDir;
    this.environment = environment;
    this.profiles = profiles != null ? profiles : List.of();
  }

  public ConfigurationResolutionResult resolve(String serviceId, String repository) {
    List<ConfigSource> sources = new ArrayList<>();
    Map<String,String> merged = new LinkedHashMap<>();
    Map<String,String> keyToSource = new HashMap<>();

    List<Path> discovered = discoverConfigFiles();
    for (Path file : discovered) {
      String profile = inferProfile(file);
      Map<String,String> flat = parseFile(file);
      ConfigSource source = recordSource(file, profile, flat.size());
      sources.add(source);
      for (Map.Entry<String,String> e : flat.entrySet()) {
        merged.put(e.getKey(), e.getValue());
        keyToSource.merge(e.getKey(), source.filePath(), (old, neu) -> neu);
      }
    }

    Map<String,String> resolved = new LinkedHashMap<>();
    List<UnresolvedRef> unresolved = new ArrayList<>();
    Set<String> visiting = new HashSet<>();
    for (Map.Entry<String,String> e : merged.entrySet()) {
      resolveValue(e.getKey(), e.getValue(), merged, resolved, visiting, unresolved, keyToSource);
    }

    IndexCoverage coverage = new IndexCoverage(
        repository + "::" + environment,
        repository,
        "HEAD",
        environment,
        com.changeatlas.core.model.IndexerType.JAVAPARSER,
        true,
        1.0,
        null, null, unresolved.size()
    );

    return new ConfigurationResolutionResult(serviceId, repository, environment,
        resolved, unresolved, sources, coverage);
  }

  private List<Path> discoverConfigFiles() {
    List<Path> files = new ArrayList<>();
    if (!Files.isDirectory(configDir)) return files;
    try (Stream<Path> stream = Files.list(configDir)) {
      stream.filter(Files::isRegularFile)
          .filter(p -> {
            String name = p.getFileName().toString().toLowerCase();
            return name.startsWith("application")
                && (name.endsWith(".yml") || name.endsWith(".yaml")
                    || name.endsWith(".properties"));
          })
          .forEach(files::add);
    } catch (IOException ignored) {}
    files.sort(Comparator.comparingInt(p -> profileRank(p.getFileName().toString())));
    return files;
  }

  private int profileRank(String name) {
    String lower = name.toLowerCase();
    if (lower.equals("application.yml") || lower.equals("application.yaml")
        || lower.equals("application.properties")) return 0;
    return 1;
  }

  private String inferProfile(Path file) {
    String name = file.getFileName().toString().toLowerCase();
    int i = name.indexOf("application-");
    if (i < 0) return "base";
    String rest = name.substring(i + "application-".length());
    int dot = rest.indexOf('.');
    return dot < 0 ? rest : rest.substring(0, dot);
  }

  private Map<String,String> parseFile(Path file) {
    String name = file.getFileName().toString().toLowerCase();
    Map<String,Object> raw;
    try (InputStream is = Files.newInputStream(file)) {
      if (name.endsWith(".properties")) {
        Properties props = new Properties();
        props.load(is);
        raw = new LinkedHashMap<>();
        for (String k : props.stringPropertyNames()) {
          raw.put(k, props.getProperty(k));
        }
      } else {
        Yaml yaml = new Yaml();
        raw = yaml.load(is);
        if (raw == null) raw = new LinkedHashMap<>();
      }
    } catch (IOException e) {
      throw new RuntimeException("Failed to read config: " + file, e);
    }
    return flatten(raw, "");
  }

  private ConfigSource recordSource(Path file, String profile, int count) {
    String type = file.getFileName().toString().toLowerCase().endsWith(".properties")
        ? "properties" : "yaml";
    return new ConfigSource(file.toString(), type, profile, environment, count);
  }

  private Map<String,String> flatten(Map<String,Object> node, String prefix) {
    Map<String,String> out = new LinkedHashMap<>();
    for (Map.Entry<String,Object> e : node.entrySet()) {
      String key = prefix.isEmpty() ? e.getKey() : prefix + "." + e.getKey();
      Object v = e.getValue();
      if (v instanceof Map) {
        out.putAll(flatten((Map<String,Object>) v, key));
      } else {
        out.put(key, String.valueOf(v));
      }
    }
    return out;
  }

  private void resolveValue(String key, String raw, Map<String,String> all,
                            Map<String,String> resolved, Set<String> visiting,
                            List<UnresolvedRef> unresolved, Map<String,String> keyToSource) {
    if (resolved.containsKey(key)) return;
    if (visiting.contains(key)) {
      unresolved.add(new UnresolvedRef("${" + key + "}", keyToSource.getOrDefault(key, key), null, null));
      return;
    }
    visiting.add(key);
    String out = substitute(raw, all, visiting, unresolved, keyToSource);
    resolved.put(key, out);
    visiting.remove(key);
  }

  private String substitute(String value, Map<String,String> all, Set<String> visiting,
                            List<UnresolvedRef> unresolved, Map<String,String> keyToSource) {
    StringBuilder sb = new StringBuilder();
    Matcher m = PLACEHOLDER.matcher(value);
    int lastEnd = 0;
    while (m.find()) {
      String placeholder = m.group(1);
      String[] parts = placeholder.split(":", 2);
      String refKey = parts[0].trim();
      String defaultVal = parts.length > 1 ? parts[1] : null;

      String resolved = null;
      if (all.containsKey(refKey)) {
        String refRaw = all.get(refKey);
        resolved = substituteNested(refRaw, all, visiting, unresolved, keyToSource);
      }
      if (resolved == null || resolved.isEmpty()) {
        if (defaultVal != null) {
          resolved = defaultVal;
        } else {
          unresolved.add(new UnresolvedRef("${" + placeholder + "}",
              keyToSource.getOrDefault(refKey, "merged-config"), null, null));
          resolved = "${" + placeholder + "}";
        }
      }
      sb.append(value, lastEnd, m.start()).append(resolved);
      lastEnd = m.end();
    }
    sb.append(value, lastEnd, value.length());
    return sb.toString();
  }

  private String substituteNested(String value, Map<String,String> all, Set<String> visiting,
                                  List<UnresolvedRef> unresolved, Map<String,String> keyToSource) {
    return substitute(value, all, visiting, unresolved, keyToSource);
  }
}
