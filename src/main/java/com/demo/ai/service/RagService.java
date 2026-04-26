package com.demo.ai.service;

import com.demo.ai.dto.request.RagQueryRequest;
import com.demo.ai.dto.response.RagResponse;
import com.demo.ai.model.KnowledgeDocument;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Service for Retrieval Augmented Generation (RAG) operations.
 */
public interface RagService {

    /**
     * Ingest a document into the vector store.
     *
     * @param file uploaded document (PDF, DOCX, TXT, etc.)
     * @return metadata record for the ingested document
     */
    KnowledgeDocument ingestDocument(MultipartFile file);

    /**
     * Answer a question grounded in the indexed knowledge base.
     *
     * @param request query request
     * @return answer with cited source chunks
     */
    RagResponse query(RagQueryRequest request);

    /**
     * List all ingested documents.
     *
     * @return list of {@link KnowledgeDocument} records
     */
    List<KnowledgeDocument> listDocuments();

    /**
     * Delete a document record (does NOT remove vectors from the store).
     *
     * @param documentId MongoDB document ID
     */
    void deleteDocument(String documentId);
}
