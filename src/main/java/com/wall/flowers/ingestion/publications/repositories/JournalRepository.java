package com.wall.flowers.ingestion.publications.repositories;

import com.wall.flowers.ingestion.publications.entities.Journal;

import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JournalRepository extends Neo4jRepository<Journal, String> {
}
