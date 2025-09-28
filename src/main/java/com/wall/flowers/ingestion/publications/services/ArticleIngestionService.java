package com.wall.flowers.ingestion.publications.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.wall.flowers.ingestion.publications.entities.Article;
import com.wall.flowers.ingestion.publications.entities.Author;
import com.wall.flowers.ingestion.publications.entities.Journal;
import com.wall.flowers.ingestion.publications.repositories.ArticleRepository;
import com.wall.flowers.ingestion.publications.repositories.AuthorRepository;
import com.wall.flowers.ingestion.publications.repositories.JournalRepository;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class ArticleIngestionService {
  private static final Logger logger = LoggerFactory.getLogger(ArticleIngestionService.class);
  private final ArticleRepository articleRepository;
  private final AuthorRepository authorRepository;
  private final JournalRepository journalRepository;
  public ArticleIngestionService(
    ArticleRepository articleRepository, 
    AuthorRepository authorRepository,
    JournalRepository journalRepository)
  {
    this.articleRepository = articleRepository;
    this.authorRepository = authorRepository;
    this.journalRepository = journalRepository;
  }
  public Article ingestArticle(JsonNode apiResponse, String pmcId) {
    JsonNode result = apiResponse.path("result").path(pmcId);
    if (result.isMissingNode()) {
      logger.error("No result found for PMC ID: {}", pmcId);
      return null;
    }
    // Create new article (MERGE will handle duplicates)
    Article article = new Article();
    article.setPmcId(pmcId);
    article.setTitle(result.path("title").asText());
    article.setVolume(result.path("volume").asText());
    article.setIssue(result.path("issue").asText());
    article.setPages(result.path("pages").asText());        
    // Extract DOI and PMID
    JsonNode articleIds = result.path("articleids");
    if (articleIds.isArray()) {
      for (JsonNode id : articleIds) {
        String idType = id.path("idtype").asText();
        String value = id.path("value").asText();
        if ("doi".equals(idType)) {
          article.setDoi(value);
        } else if ("pmid".equals(idType)) {
          article.setPmid(value);
        }
      }
    }        
    // Set date as string
    String pubDate = result.path("pubdate").asText();
    if (!pubDate.isEmpty()) {
      article.setPublishDate(pubDate);
    }        
    // Create or find journal
    String journalName = result.path("fulljournalname").asText();
    String shortName = result.path("source").asText();
    if (!journalName.isEmpty()) {
      Journal journal = new Journal(journalName, shortName);
      article.setJournal(journal);
    }        
    // Create or find authors
    Set<Author> authors = new HashSet<>();
    JsonNode authorsNode = result.path("authors");
    if (authorsNode.isArray()) {
      for (JsonNode authorNode : authorsNode) {
        String name = authorNode.path("name").asText();
        String authType = authorNode.path("authtype").asText();
        if (!name.isEmpty()) {
          Author author = new Author(name, authType);
          authors.add(author);
        }
      }
    }
    if (!authors.isEmpty()) {
      article.setAuthors(authors);
    }        
    Article savedArticle = articleRepository.save(article);
    logger.debug("Article {} saved successfully", pmcId);
    return savedArticle;
  }
}
