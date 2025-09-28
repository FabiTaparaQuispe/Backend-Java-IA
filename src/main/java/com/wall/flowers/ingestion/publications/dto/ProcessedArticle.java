package com.wall.flowers.ingestion.publications.dto;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.Data;

@Data
public class ProcessedArticle {
  private String pmcId;
  private JsonNode metadata;
  public ProcessedArticle(String pmcId, JsonNode metadata) {
    this.pmcId = pmcId;
    this.metadata = metadata;
  }
}
