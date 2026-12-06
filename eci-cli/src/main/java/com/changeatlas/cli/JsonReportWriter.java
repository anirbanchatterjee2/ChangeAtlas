package com.changeatlas.cli;

import com.changeatlas.core.model.ImpactReport;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.IOException;
import java.nio.file.*;

/**
 * Serializes an ImpactReport to machine-readable JSON.
 */
public class JsonReportWriter {

  private final ObjectMapper om = new ObjectMapper()
      .enable(SerializationFeature.INDENT_OUTPUT)
      .registerModule(new JavaTimeModule());

  public String write(ImpactReport report) throws IOException {
    return om.writeValueAsString(report);
  }

  public void writeToFile(ImpactReport report, Path file) throws IOException {
    om.enable(SerializationFeature.INDENT_OUTPUT);
    Files.createDirectories(file.getParent());
    Files.writeString(file, om.writeValueAsString(report));
  }
}
