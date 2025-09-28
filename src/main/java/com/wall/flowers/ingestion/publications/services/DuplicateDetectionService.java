package com.wall.flowers.ingestion.publications.services;

import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashSet;
import java.util.Set;
import java.util.ArrayList;
import java.util.List;

@Service
public class DuplicateDetectionService {
  private static final Logger logger = LoggerFactory.getLogger(DuplicateDetectionService.class);
  private final Set<String> seenPmcIds = new HashSet<>();
  private final Set<String> seenTitles = new HashSet<>();
  private final List<String> duplicatePmcIds = new ArrayList<>();
  private final List<String> duplicateTitles = new ArrayList<>();
  private int duplicatePmcCount = 0;
  private int duplicateTitleCount = 0;
  public boolean isDuplicatePmcId(String pmcId) {
    if (pmcId != null && !seenPmcIds.add(pmcId)) {
      duplicatePmcCount++;
      duplicatePmcIds.add(pmcId);
      logger.warn("Duplicate PMC ID detected: {}", pmcId);
      return true;
    }
    return false;
  }
  public boolean isDuplicateTitle(String title) {
    if (title != null && !title.trim().isEmpty() && !seenTitles.add(title.trim().toLowerCase())) {
      duplicateTitleCount++;
      duplicateTitles.add(title);
      logger.warn("Duplicate title detected: {}", title);
      return true;
    }
    return false;
  }
  public List<String> getDuplicatePmcIds() { return duplicatePmcIds; }
  public List<String> getDuplicateTitles() { return duplicateTitles; }
  public int getDuplicatePmcCount() { return duplicatePmcCount; }
  public int getDuplicateTitleCount() { return duplicateTitleCount; }
  public int getUniquePmcCount() { return seenPmcIds.size(); }
  public int getUniqueTitleCount() { return seenTitles.size(); }
  public void reset() {
    seenPmcIds.clear();
    seenTitles.clear();
    duplicatePmcIds.clear();
    duplicateTitles.clear();
    duplicatePmcCount = 0;
    duplicateTitleCount = 0;
  }
}
