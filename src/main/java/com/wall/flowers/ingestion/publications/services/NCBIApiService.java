package com.wall.flowers.ingestion.publications.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wall.flowers.ingestion.publications.client.NCBIClient;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class NCBIApiService {
  private final NCBIClient ncbiClient;
  private final ObjectMapper objectMapper;
  @Value("${ncbi.api.email}")
  private String email;
  @Value("${ncbi.api.tool}")
  private String tool;
  private static final Pattern PMC_ID_PATTERN = Pattern.compile("PMC(\\d+)");
  public NCBIApiService(NCBIClient ncbiClient) {
    this.ncbiClient = ncbiClient;
    this.objectMapper = new ObjectMapper();
  }
  public String extractPmcId(String pmcUrl) {
    Matcher matcher = PMC_ID_PATTERN.matcher(pmcUrl);
    return matcher.find() ? matcher.group(1) : null;
  }
  public JsonNode getArticleMetadata(String pmcId) {
    try {
      String response = ncbiClient.getArticleMetadata("pmc", pmcId, "json", email, tool);
      JsonNode jsonResponse = objectMapper.readTree(response);
      // Check if API returned an error in the response
      if (jsonResponse.has("error")) {
        return createErrorNode("API returned error: " + jsonResponse.get("error").asText());
      }
      return jsonResponse;
    } catch (Exception e) {
      return createErrorNode("Failed to fetch metadata for PMC ID: " + pmcId + ". Reason: " + e.getMessage());
    }
  }
  public String getArticleContent(String pmcId) {
    try {
      return ncbiClient.getArticleContent("pmc", pmcId, "xml", email, tool);
    } catch (Exception e) {
      return "<error>Failed to fetch content for PMC ID: " + pmcId + "</error>";
    }
  }    
  private JsonNode createErrorNode(String message) {
    try {
      return objectMapper.readTree("{\"error\":\"" + message + "\"}");
    } catch (Exception e) {
      return objectMapper.createObjectNode();
    }
  }
}
