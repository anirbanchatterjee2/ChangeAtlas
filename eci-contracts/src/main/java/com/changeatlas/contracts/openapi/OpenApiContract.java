package com.changeatlas.contracts.openapi;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;
import java.util.stream.Stream;

/**
 * Minimal OpenAPI 3.x parser producing a contract model independent of any generator.
 */
public class OpenApiContract {
  public final String openapiVersion;
  public final String serviceName;
  public final List<Operation> operations = new ArrayList<>();
  public final Map<String, JsonNode> schemas = new LinkedHashMap<>();

  public OpenApiContract(String openapiVersion, String serviceName) {
    this.openapiVersion = openapiVersion;
    this.serviceName = serviceName;
  }

  public record Operation(String httpMethod, String path, String operationId,
                          String requestBodySchema, List<String> responseSchemas) {}

  public static OpenApiContract parse(String serviceName, String content) throws Exception {
    ObjectMapper om = new ObjectMapper();
    JsonNode root = om.readTree(content);
    String version = root.path("openapi").asText("unknown");
    OpenApiContract contract = new OpenApiContract(version, serviceName);

    JsonNode paths = root.path("paths");
    if (paths.isObject()) {
      Iterator<Map.Entry<String,JsonNode>> pathIt = paths.fields();
      while (pathIt.hasNext()) {
        Map.Entry<String,JsonNode> pe = pathIt.next();
        String path = pe.getKey();
        JsonNode pathItem = pe.getValue();
        if (!pathItem.isObject()) continue;
        Iterator<Map.Entry<String,JsonNode>> opIt = pathItem.fields();
        while (opIt.hasNext()) {
          Map.Entry<String,JsonNode> oe = opIt.next();
          String method = oe.getKey();
          if (!Set.of("get","post","put","patch","delete","options","head").contains(method)) continue;
          JsonNode op = oe.getValue();
          String operationId = op.path("operationId").asText(null);
          String reqSchema = null;
          JsonNode rb = op.path("requestBody");
          if (!rb.isMissingNode()) {
            JsonNode ref = rb.path("content").path("application/json").path("schema");
            if (!ref.isMissingNode() && ref.has("$ref")) {
              reqSchema = schemaName(ref.path("$ref").asText());
            }
          }
          List<String> respSchemas = new ArrayList<>();
          JsonNode responses = op.path("responses");
          if (responses.isObject()) {
            Iterator<Map.Entry<String,JsonNode>> ri = responses.fields();
            while (ri.hasNext()) {
              Map.Entry<String,JsonNode> re = ri.next();
              JsonNode schema = re.getValue().path("content").path("application/json").path("schema");
              if (!schema.isMissingNode() && schema.has("$ref")) {
                respSchemas.add(schemaName(schema.path("$ref").asText()));
              }
            }
          }
          contract.operations.add(new Operation(method.toUpperCase(), path, operationId,
              reqSchema, respSchemas));
        }
      }
    }

    JsonNode schemasNode = root.path("components").path("schemas");
    if (schemasNode.isObject()) {
      Iterator<Map.Entry<String,JsonNode>> si = schemasNode.fields();
      while (si.hasNext()) {
        Map.Entry<String,JsonNode> se = si.next();
        contract.schemas.put(se.getKey(), se.getValue());
      }
    }
    return contract;
  }

  private static String schemaName(String ref) {
    // #/components/schemas/CustomerData -> CustomerData
    int i = ref.lastIndexOf('/');
    return i >= 0 ? ref.substring(i + 1) : ref;
  }

  public Optional<Operation> findOperation(String httpMethod, String path) {
    return operations.stream()
        .filter(o -> o.httpMethod.equalsIgnoreCase(httpMethod) && o.path.equals(path))
        .findFirst();
  }
}
