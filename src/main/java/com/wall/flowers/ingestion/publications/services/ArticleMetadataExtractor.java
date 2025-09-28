package com.wall.flowers.ingestion.publications.service;

import com.fasterxml.jackson.databind.JsonNode;

import com.wall.flowers.ingestion.publications.dto.ArticleMetadata;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class ArticleMetadataExtractor {
  private static final DateTimeFormatter[] DATE_FORMATTERS = {
    DateTimeFormatter.ofPattern("yyyy/MM/dd"),
    DateTimeFormatter.ofPattern("yyyy-MM-dd"),
    DateTimeFormatter.ofPattern("yyyy/MM"),
    DateTimeFormatter.ofPattern("yyyy-MM"),
    DateTimeFormatter.ofPattern("yyyy")
  };
  /**
    * Extrae metadatos de la respuesta JSON de NCBI ESummary
  */
  public ArticleMetadata extractFromESummary(JsonNode response, String pmcId, String originalUrl) {
    try {
      JsonNode result = response.path("result").path(pmcId);
      if (result.isMissingNode()) {
        return createEmptyMetadata(pmcId, originalUrl);
      }
      String title = result.path("title").asText("");
      String journal = result.path("fulljournalname").asText("");
      String doi = result.path("elocationid").asText("");
      // Extraer autores
      List<String> authors = extractAuthors(result.path("authors"));
      // Extraer fecha de publicación
      LocalDate publishDate = extractPublishDate(result);
      return new ArticleMetadata(
        pmcId,
        title,
        authors,
        journal,
        publishDate,
        doi,
        "", // Abstract no disponible en ESummary
        List.of(), // Keywords no disponibles en ESummary
        originalUrl
      ); 
    } catch (Exception e) {
      return createEmptyMetadata(pmcId, originalUrl);
    }
  }
  private List<String> extractAuthors(JsonNode authorsNode) {
    List<String> authors = new ArrayList<>();
      if (authorsNode.isArray()) {
        for (JsonNode author : authorsNode) {
          String name = author.path("name").asText("");
          if (!name.isEmpty()) {
            authors.add(name);
          }
        }
      }
    return authors;
  }
  private LocalDate extractPublishDate(JsonNode result) {
    String pubDate = result.path("pubdate").asText("");
    if (pubDate.isEmpty()) {
      return null;
    }
    // Intentar diferentes formatos de fecha
    for (DateTimeFormatter formatter : DATE_FORMATTERS) {
      try {
        return LocalDate.parse(pubDate, formatter);
      } catch (Exception ignored) {
        // Continuar con el siguiente formato
      }
    }
    // Si no se puede parsear, intentar extraer solo el año
    try {
      String year = pubDate.replaceAll("[^0-9]", "").substring(0, 4);
      return LocalDate.of(Integer.parseInt(year), 1, 1);
    } catch (Exception e) {
      return null;
    }
  }
  private ArticleMetadata createEmptyMetadata(String pmcId, String originalUrl) {
    return new ArticleMetadata(
      pmcId,
      "",
      List.of(),
      "",
      null,
      "",
      "",
      List.of(),
      originalUrl
    );
  }
}
