package com.wall.flowers.ingestion.publications.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "ncbi-api", url = "${ncbi.api.url}")
public interface NCBIClient {
  @GetMapping("/esummary.fcgi")
  String getArticleMetadata(
    @RequestParam("db") String database,
    @RequestParam("id") String pmcId,
    @RequestParam("retmode") String returnMode,
    @RequestParam("email") String email,
    @RequestParam("tool") String tool
  );
  @GetMapping("/efetch.fcgi")
  String getArticleContent(
    @RequestParam("db") String database,
    @RequestParam("id") String pmcId,
    @RequestParam("retmode") String returnMode,
    @RequestParam("email") String email,
    @RequestParam("tool") String tool
  );
}
