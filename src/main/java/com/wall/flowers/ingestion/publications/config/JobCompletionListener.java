package com.wall.flowers.ingestion.publications.config;

import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.stereotype.Component;

import org.neo4j.driver.Driver;

import com.wall.flowers.ingestion.publications.services.MetricsService;
import com.wall.flowers.ingestion.publications.services.DuplicateDetectionService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class JobCompletionListener implements JobExecutionListener {
  private static final Logger logger = LoggerFactory.getLogger(JobCompletionListener.class);
  private final MetricsService metricsService;
  private final DuplicateDetectionService duplicateDetectionService;
  private final Driver driver;
  public JobCompletionListener(MetricsService metricsService, DuplicateDetectionService duplicateDetectionService, Driver driver) {
    this.metricsService = metricsService;
    this.duplicateDetectionService = duplicateDetectionService;
    this.driver = driver;
  }
  @Override
  public void afterJob(JobExecution jobExecution) {
    logger.info("=== BATCH JOB METRICS ===");
    logger.info("Status: {}", jobExecution.getStatus());
    logger.info("CSV Records Read: {}", metricsService.getCsvRecordsRead());
    logger.info("API Calls Success: {}", metricsService.getApiCallsSuccess());
    logger.info("API Calls Failure: {}", metricsService.getApiCallsFailure());
    logger.info("Neo4j Save Success: {}", metricsService.getNeo4jSaveSuccess());
    logger.info("Neo4j Save Failure: {}", metricsService.getNeo4jSaveFailure());
    logger.info("Duplicate PMC IDs: {}", duplicateDetectionService.getDuplicatePmcCount());
    logger.info("Duplicate Titles: {}", duplicateDetectionService.getDuplicateTitleCount());
    if (!duplicateDetectionService.getDuplicatePmcIds().isEmpty()) {
      logger.info("=== DUPLICATE PMC IDs ===");
      duplicateDetectionService.getDuplicatePmcIds().forEach(pmcId -> 
        logger.info("Duplicate PMC ID: {}", pmcId));
    }
    if (!duplicateDetectionService.getDuplicateTitles().isEmpty()) {
      logger.info("=== DUPLICATE TITLES ===");
      duplicateDetectionService.getDuplicateTitles().forEach(title -> 
        logger.info("Duplicate Title: {}", title));
    }
    try (var session = driver.session()) {
      var result = session.run("MATCH (a:Article) RETURN count(a) as articleCount");
      if (result.hasNext()) {
        int actualCount = result.next().get("articleCount").asInt();
        logger.info("Actual Articles in Neo4j: {}", actualCount);
        int difference = metricsService.getNeo4jSaveSuccess() - actualCount;
        if (difference > 0) {
          logger.warn("Possible duplicates: {} processed but only {} unique in Neo4j", 
                     metricsService.getNeo4jSaveSuccess(), actualCount);
        }
      }
    } catch (Exception e) {
      logger.error("Failed to count articles in Neo4j: {}", e.getMessage());
    }
    logger.info("Batch job completed. Shutting down application");
    System.exit(0);
  }
}
