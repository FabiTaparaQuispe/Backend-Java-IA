package com.wall.flowers.ingestion.publications.repositories;

import com.wall.flowers.ingestion.publications.entities.Author;

import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuthorRepository extends Neo4jRepository<Author, String> {
  @Query("MATCH (author:Author)<-[:AUTHORED_BY]-(a:Article) RETURN author, count(a) as articleCount ORDER BY articleCount DESC")
  List<Author> findMostProductiveAuthors();
  @Query("MATCH (a1:Author)<-[:AUTHORED_BY]-(article:Article)-[:AUTHORED_BY]->(a2:Author) WHERE a1.name = $authorName AND a1 <> a2 RETURN DISTINCT a2")
  List<Author> findCollaborators(String authorName);
}
