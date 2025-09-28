package com.wall.flowers.ingestion.publications.batch;

import com.wall.flowers.ingestion.publications.dto.CsvRecord;
import com.wall.flowers.ingestion.publications.services.MetricsService;

import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.batch.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.item.file.transform.DelimitedLineTokenizer;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class ArticleItemReader extends FlatFileItemReader<CsvRecord> {
  private static final Logger logger = LoggerFactory.getLogger(ArticleItemReader.class);
  private final MetricsService metricsService;
  public ArticleItemReader(MetricsService metricsService) {
    this.metricsService = metricsService;
    setName("articleItemReader");
    setResource(new ClassPathResource("PMC.csv"));
    setLinesToSkip(1);
    DefaultLineMapper<CsvRecord> lineMapper = new DefaultLineMapper<>();
    DelimitedLineTokenizer tokenizer = new DelimitedLineTokenizer();
    tokenizer.setNames("title", "link");
    tokenizer.setDelimiter(",");
    tokenizer.setQuoteCharacter('"');
    BeanWrapperFieldSetMapper<CsvRecord> fieldSetMapper = new BeanWrapperFieldSetMapper<>();
    fieldSetMapper.setTargetType(CsvRecord.class);
    lineMapper.setLineTokenizer(tokenizer);
    lineMapper.setFieldSetMapper(fieldSetMapper);
    setLineMapper(lineMapper);
  }
  @Override
  public CsvRecord read() throws Exception {
    CsvRecord record = super.read();
    if (record != null) {
      metricsService.incrementCsvRecordsRead();
      logger.info("Reading CSV record - Title: '{}'", record.getTitle());
    }
    return record;
  }
}
