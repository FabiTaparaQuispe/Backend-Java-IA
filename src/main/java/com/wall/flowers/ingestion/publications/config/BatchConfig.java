package com.wall.flowers.ingestion.publications.config;

import com.wall.flowers.ingestion.publications.batch.ArticleItemProcessor;
import com.wall.flowers.ingestion.publications.batch.ArticleItemWriter;
import com.wall.flowers.ingestion.publications.batch.ArticleItemReader;
import com.wall.flowers.ingestion.publications.dto.CsvRecord;
import com.wall.flowers.ingestion.publications.dto.ProcessedArticle;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class BatchConfig {
  @Bean
  public Job importArticlesJob(JobRepository jobRepository, Step importStep, JobCompletionListener listener) {
    return new JobBuilder("importArticlesJob", jobRepository)
      .listener(listener)
      .start(importStep)
      .build();
  }
  @Bean
  public TaskExecutor taskExecutor() {
    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
    executor.setCorePoolSize(1);
    executor.setMaxPoolSize(1);
    executor.setQueueCapacity(10);
    executor.setThreadNamePrefix("batch-");
    executor.initialize();
    return executor;
  }
  @Bean
  public Step importStep(
    JobRepository jobRepository,
    PlatformTransactionManager transactionManager,
    ArticleItemReader reader,
    ArticleItemProcessor processor,
    ArticleItemWriter writer,
    TaskExecutor taskExecutor
  ) {
    return new StepBuilder("importStep", jobRepository)
      .<CsvRecord, ProcessedArticle>chunk(4, transactionManager)
      .reader(reader)
      .processor(processor)
      .writer(writer)
      .taskExecutor(taskExecutor)
      .build();
  }
}
