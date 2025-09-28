package com.wall.flowers.ingestion.publications.dto;

import java.time.LocalDate;
import java.util.List;

public record ArticleMetadata(
  String pmcId,
  String title,
  List<String> authors,
  String journal,
  LocalDate publishDate,
  String doi,
  String abstractText,
  List<String> keywords,
  String pmcUrl
) {}
