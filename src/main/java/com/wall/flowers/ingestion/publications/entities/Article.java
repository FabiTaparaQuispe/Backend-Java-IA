package com.wall.flowers.ingestion.publications.entities;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Relationship;

import java.util.Set;

@Node
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Article {
  @Id
  private String pmcId;
  private String title;
  private String volume;
  private String issue;
  private String pages;
  private String doi;
  private String pmid;
  private String publishDate;
  @Relationship(type = "PUBLISHED_IN")
  private Journal journal;
  @Relationship(type = "AUTHORED_BY")
  private Set<Author> authors;
  public Article(String pmcId, String title) {
    this.pmcId = pmcId;
    this.title = title;
  }
}
