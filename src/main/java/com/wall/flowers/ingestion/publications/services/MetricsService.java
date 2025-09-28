package com.wall.flowers.ingestion.publications.services;

import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicInteger;

@Service
public class MetricsService {
  private final AtomicInteger csvRecordsRead = new AtomicInteger(0);
  private final AtomicInteger apiCallsSuccess = new AtomicInteger(0);
  private final AtomicInteger apiCallsFailure = new AtomicInteger(0);
  private final AtomicInteger neo4jSaveSuccess = new AtomicInteger(0);
  private final AtomicInteger neo4jSaveFailure = new AtomicInteger(0);
  public void incrementCsvRecordsRead() {
    csvRecordsRead.incrementAndGet();
  }
  public void incrementApiCallsSuccess() {
    apiCallsSuccess.incrementAndGet();
  }
  public void incrementApiCallsFailure() {
    apiCallsFailure.incrementAndGet();
  }
  public void incrementNeo4jSaveSuccess() {
    neo4jSaveSuccess.incrementAndGet();
  }
  public void incrementNeo4jSaveFailure() {
    neo4jSaveFailure.incrementAndGet();
  }
  public int getCsvRecordsRead() { return csvRecordsRead.get(); }
  public int getApiCallsSuccess() { return apiCallsSuccess.get(); }
  public int getApiCallsFailure() { return apiCallsFailure.get(); }
  public int getNeo4jSaveSuccess() { return neo4jSaveSuccess.get(); }
  public int getNeo4jSaveFailure() { return neo4jSaveFailure.get(); }
  public void reset() {
    csvRecordsRead.set(0);
    apiCallsSuccess.set(0);
    apiCallsFailure.set(0);
    neo4jSaveSuccess.set(0);
    neo4jSaveFailure.set(0);
  }
}
