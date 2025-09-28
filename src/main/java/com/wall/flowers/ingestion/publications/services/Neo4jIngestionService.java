package com.wall.flowers.ingestion.publications.services;

import com.fasterxml.jackson.databind.JsonNode;

import com.wall.flowers.ingestion.publications.entities.Article;

import org.neo4j.driver.Driver;

import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

@Service
public class Neo4jIngestionService {
  private static final Logger logger = LoggerFactory.getLogger(Neo4jIngestionService.class);
  private final Driver driver;
  public Neo4jIngestionService(Driver driver) {
    this.driver = driver;
  }
  public Article ingestArticle(JsonNode apiResponse, String pmcId) {
    JsonNode result = apiResponse.path("result").path(pmcId);
    if (result.isMissingNode()) {
      return null;
    }
    try (var session = driver.session()) {
      // Create article with MERGE
      String title = result.path("title").asText();
      String volume = result.path("volume").asText();
      String issue = result.path("issue").asText();
      String pages = result.path("pages").asText();
      String publishDate = result.path("pubdate").asText();
      String doi = "";
      String pmid = "";
      JsonNode articleIds = result.path("articleids");
      if (articleIds.isArray()) {
        for (JsonNode id : articleIds) {
          String idType = id.path("idtype").asText();
          String value = id.path("value").asText();
          if ("doi".equals(idType)) {
            doi = value;
          } else if ("pmid".equals(idType)) {
            pmid = value;
          }
        }
      }
      // Create article
      var articleResult = session.run("""
        MERGE (a:Article {pmcId: $pmcId})
          SET a.title = $title,
              a.volume = $volume,
              a.issue = $issue,
              a.pages = $pages,
              a.doi = $doi,
              a.pmid = $pmid,
              a.publishDate = $publishDate
        RETURN a.pmcId as pmcId
        """, Map.of(
          "pmcId", pmcId,
          "title", title,
          "volume", volume,
          "issue", issue,
          "pages", pages,
          "doi", doi,
          "pmid", pmid,
          "publishDate", publishDate
          ));
      
      if (!articleResult.hasNext()) {
        logger.error("Failed to create/update article for PMC ID: {}", pmcId);
        return null;
      }
      // Create journal relationship
      String journalName = result.path("fulljournalname").asText();
      String shortName = result.path("source").asText();
      if (!journalName.isEmpty()) {
        try {
          session.run("""
            MERGE (j:Journal {name: $journalName})
            SET j.shortName = $shortName
            WITH j
            MATCH (a:Article {pmcId: $pmcId})
            MERGE (a)-[:PUBLISHED_IN]->(j)
            """, Map.of(
              "journalName", journalName,
              "shortName", shortName,
              "pmcId", pmcId
              ));
        } catch (Exception e) {
          logger.error("Failed to create journal relationship for PMC ID {}: {}", pmcId, e.getMessage());
        }
      }   
      // Create author relationships
      JsonNode authorsNode = result.path("authors");
      if (authorsNode.isArray()) {
        int authorCount = 0;
        for (JsonNode authorNode : authorsNode) {
          String name = authorNode.path("name").asText();
          String authType = authorNode.path("authtype").asText();
          if (!name.isEmpty()) {
            try {
              session.run("""
                MERGE (au:Author {name: $name})
                SET au.authType = $authType
                WITH au
                MATCH (a:Article {pmcId: $pmcId})
                MERGE (a)-[:AUTHORED_BY]->(au)
                """, Map.of(
                  "name", name,
                  "authType", authType,
                  "pmcId", pmcId
                ));
              authorCount++;
            } catch (Exception e) {
              logger.error("Failed to create author {} for PMC ID {}: {}", name, pmcId, e.getMessage());
            }
          }
        }
      }
    }
    Article article = new Article();
    article.setPmcId(pmcId);
    article.setTitle(result.path("title").asText());
    return article;
  }
}
