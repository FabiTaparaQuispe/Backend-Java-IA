package com.wall.flowers.ingestion.publications.batch;

import com.wall.flowers.ingestion.publications.dto.ProcessedArticle;
import com.wall.flowers.ingestion.publications.services.ArticleIngestionService;
import com.wall.flowers.ingestion.publications.services.MetricsService;

import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.stereotype.Component;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class ArticleItemWriter implements ItemWriter<ProcessedArticle> {
  private static final Logger logger = LoggerFactory.getLogger(ArticleItemWriter.class);
  private final ArticleIngestionService ingestionService;
  private final MetricsService metricsService;
  
  public ArticleItemWriter(ArticleIngestionService ingestionService, MetricsService metricsService) {
    this.ingestionService = ingestionService;
    this.metricsService = metricsService;
  }
  @Override
  public void write(Chunk<? extends ProcessedArticle> chunk) throws Exception {
    for (ProcessedArticle processedArticle : chunk.getItems()) {
      if (processedArticle != null) {
        boolean success = false;
        int retries = 3;
        for (int i = 0; i < retries && !success; i++) {
          try {
            if (i > 0) {
              Thread.sleep(2000);
            }
            ingestionService.ingestArticle(processedArticle.getMetadata(), processedArticle.getPmcId());
            metricsService.incrementNeo4jSaveSuccess();
            logger.info("PMC ID {} ingested successfully", processedArticle.getPmcId());
            success = true;
          } catch (Exception e) {
            logger.warn("Attempt {} failed for PMC ID {}: {}", (i + 1), processedArticle.getPmcId(), e.getMessage());
            if (i == retries - 1) {
              metricsService.incrementNeo4jSaveFailure();
              logger.error("Skipping PMC ID {} after {} attempts", processedArticle.getPmcId(), retries);
            }
          }
        }
      }
    }
  }
}
