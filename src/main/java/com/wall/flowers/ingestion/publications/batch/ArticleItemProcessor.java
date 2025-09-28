package com.wall.flowers.ingestion.publications.batch;

import com.fasterxml.jackson.databind.JsonNode;

import com.wall.flowers.ingestion.publications.dto.CsvRecord;
import com.wall.flowers.ingestion.publications.dto.ProcessedArticle;
import com.wall.flowers.ingestion.publications.services.NCBIApiService;
import com.wall.flowers.ingestion.publications.services.MetricsService;
import com.wall.flowers.ingestion.publications.services.DuplicateDetectionService;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class ArticleItemProcessor implements ItemProcessor<CsvRecord, ProcessedArticle> {
  private static final Logger logger = LoggerFactory.getLogger(ArticleItemProcessor.class);
  private final NCBIApiService ncbiApiService;
  private final MetricsService metricsService;
  private final DuplicateDetectionService duplicateDetectionService;
  public ArticleItemProcessor(NCBIApiService ncbiApiService, MetricsService metricsService, DuplicateDetectionService duplicateDetectionService) {
    this.ncbiApiService = ncbiApiService;
    this.metricsService = metricsService;
    this.duplicateDetectionService = duplicateDetectionService;
  }
  @Override
  public ProcessedArticle process(CsvRecord csvRecord) throws Exception {
    String pmcId = ncbiApiService.extractPmcId(csvRecord.getLink());
    if (pmcId == null) {
      logger.warn("Invalid PMC link, skipping record: {}", csvRecord.getLink());
      return null;
    }
    // Check for duplicates
    if (duplicateDetectionService.isDuplicatePmcId(pmcId)) {
      logger.warn("Skipping duplicate PMC ID: {}", pmcId);
      return null;
    }
    if (duplicateDetectionService.isDuplicateTitle(csvRecord.getTitle())) {
      logger.warn("Duplicate title detected for PMC ID {}: {}", pmcId, csvRecord.getTitle());
      // Continue processing but log the duplicate
    }
    JsonNode metadata = ncbiApiService.getArticleMetadata(pmcId);
    if (metadata.has("error")) {
      metricsService.incrementApiCallsFailure();
      logger.error("API error for PMC ID {}: {}", pmcId, metadata.get("error").asText());
      logger.debug("Full API response for PMC ID {}: {}", pmcId, metadata.toString());
      return null;
    }
    metricsService.incrementApiCallsSuccess();
    logger.info("Processed PMC ID: {}", pmcId);
    Thread.sleep(250);
    return new ProcessedArticle(pmcId, metadata);
  }
}
