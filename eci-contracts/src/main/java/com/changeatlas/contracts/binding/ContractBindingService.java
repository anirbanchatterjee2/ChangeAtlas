package com.changeatlas.contracts.binding;

import com.changeatlas.indexer.java.JavaClass;
import com.changeatlas.indexer.java.JavaField;
import com.changeatlas.indexer.java.JavaIndexResult;
import com.changeatlas.indexer.java.JavaMethod;
import com.changeatlas.contracts.openapi.OpenApiContract;
import com.changeatlas.contracts.openapi.SymbolToSchemaBinding;
import com.changeatlas.contracts.openapi.BindingKind;
import com.changeatlas.contracts.kafka.KafkaTopicContract;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Contract binding: joins changed Java symbols to the OpenAPI schemas and Kafka topics
 * they feed. This is the heart of impact analysis -- a changed DTO only matters if it is
 * bound to a contract. Consumers that define their own DTO copy are contract-linked, not
 * symbol-linked (see ADR-0005).
 */
public class ContractBindingService {

  /** Bind DTOs used as @RequestBody or return types to OpenAPI schemas. */
  public List<SymbolToSchemaBinding> bindToOpenApi(JavaIndexResult index, OpenApiContract contract) {
    List<SymbolToSchemaBinding> bindings = new ArrayList<>();
    for (JavaClass cls : index.classes()) {
      for (JavaMethod m : cls.methods()) {
        // Request body binding: method parameter whose type matches a schema
        for (int i = 0; i < m.parameterTypes().size(); i++) {
          String paramType = m.parameterTypes().get(i);
          String simple = simpleName(paramType);
          if (contract.schemas.containsKey(simple)) {
            bindings.add(new SymbolToSchemaBinding(
                cls.fullyQualifiedName(), simple, m.sourceFile(), m.line(), BindingKind.REQUEST_BODY));
          }
        }
        // Return type binding
        String ret = m.returnType();
        if (ret != null && contract.schemas.containsKey(simpleName(ret))) {
          bindings.add(new SymbolToSchemaBinding(
              cls.fullyQualifiedName(), simpleName(ret), m.sourceFile(), m.line(), BindingKind.RESPONSE));
        }
      }
    }
    return bindings;
  }

  /** Build Kafka topic contracts from producer/consumer class info. */
  public List<KafkaTopicContract> buildKafkaContracts(JavaIndexResult index,
                                                      Map<String, List<String>> topicToProducers,
                                                      Map<String, List<String>> topicToConsumers,
                                                      String environment) {
    List<KafkaTopicContract> contracts = new ArrayList<>();
    Set<String> topics = new LinkedHashSet<>();
    topics.addAll(topicToProducers.keySet());
    topics.addAll(topicToConsumers.keySet());
    for (String topic : topics) {
      contracts.add(new KafkaTopicContract(
          topic,
          environment,
          topicToProducers.getOrDefault(topic, List.of()),
          topicToConsumers.getOrDefault(topic, List.of()),
          null, // schemaRef unresolved unless schema registry consulted
          "UNKNOWN"
      ));
    }
    return contracts;
  }

  /** Extract likely KafkaTemplate value type DTOs from a class's fields/methods heuristically. */
  public List<String> kafkaTemplateValueTypes(JavaClass cls) {
    List<String> types = new ArrayList<>();
    for (JavaField f : cls.fields()) {
      String t = f.type();
      if (t.contains("KafkaTemplate") || t.contains("ProducerFactory") || t.contains("StreamBridge")) {
        // Approximate: the enclosing class owns the template; binding resolved by caller to topic.
        types.add(cls.simpleName());
      }
    }
    return types;
  }

  private String simpleName(String fqn) {
    if (fqn == null) return null;
    int i = Math.max(fqn.lastIndexOf('.'), fqn.lastIndexOf('$'));
    return i >= 0 ? fqn.substring(i + 1) : fqn;
  }
}
