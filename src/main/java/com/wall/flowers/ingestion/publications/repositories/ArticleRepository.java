package com.wall.flowers.ingestion.publications.repositories;

import com.wall.flowers.ingestion.publications.entities.Article;

import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ArticleRepository extends Neo4jRepository<Article, String> {
  @Query("MATCH (a:Article)-[:AUTHORED_BY]->(author:Author) WHERE author.name = $authorName RETURN a")
  List<Article> findByAuthorName(String authorName);
  @Query("MATCH (a:Article)-[:PUBLISHED_IN]->(j:Journal) WHERE j.name = $journalName RETURN a")
  List<Article> findByJournalName(String journalName);
  @Query("MATCH (a:Article) WHERE a.title CONTAINS $keyword RETURN a")
  List<Article> findByTitleContaining(String keyword);
}
