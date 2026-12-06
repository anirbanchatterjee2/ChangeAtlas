package com.changeatlas.contracts.kafka;

import java.util.List;
import java.util.Objects;

/**
 * Kafka topic contract: a topic, its producing services, and consuming services.
 */
public record KafkaTopicContract(
    String topic,
    String environment,
    List<String> producers,
    List<String> consumers,
    String schemaRef,
    String schemaFormat   // AVRO | JSON | PROTOBUF | UNKNOWN
) {
  public KafkaTopicContract {
    Objects.requireNonNull(topic, "topic");
    Objects.requireNonNull(environment, "environment");
    Objects.requireNonNull(producers, "producers");
    Objects.requireNonNull(consumers, "consumers");
    Objects.requireNonNull(schemaFormat, "schemaFormat");
  }
}
