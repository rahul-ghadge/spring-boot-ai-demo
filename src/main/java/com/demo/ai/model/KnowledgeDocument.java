package com.demo.ai.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Represents an uploaded document ingested into the RAG pipeline.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "knowledge_documents")
public class KnowledgeDocument implements Serializable {

    @Id
    private String id;

    private String filename;
    private String contentType;
    private long fileSizeBytes;

    /** Number of chunks created from this document. */
    private int chunkCount;

    /** Processing status: PENDING | PROCESSING | INDEXED | FAILED */
    private String status;

    private String errorMessage;

    @CreatedDate
    private LocalDateTime uploadedAt;
}
