package com.demo.ai.repository;

import com.demo.ai.model.KnowledgeDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for {@link KnowledgeDocument} documents.
 */
@Repository
public interface KnowledgeDocumentRepository extends MongoRepository<KnowledgeDocument, String> {

    List<KnowledgeDocument> findByStatus(String status);

    List<KnowledgeDocument> findByFilenameContainingIgnoreCase(String filename);
}
