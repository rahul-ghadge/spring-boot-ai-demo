package com.demo.ai.service;

import com.demo.ai.dto.request.EmbeddingRequest;
import com.demo.ai.dto.request.VectorSearchRequest;
import com.demo.ai.dto.response.EmbeddingResponse;
import com.demo.ai.dto.response.VectorSearchResponse;

/**
 * Service for embedding generation and vector similarity search.
 */
public interface EmbeddingService {

    /**
     * Generate an embedding vector for the given text using OpenAI's embedding model.
     *
     * @param request embedding request
     * @return {@link EmbeddingResponse} containing the float vector
     */
    EmbeddingResponse generateEmbedding(EmbeddingRequest request);

    /**
     * Perform a semantic similarity search against the MongoDB Atlas vector store.
     *
     * @param request vector search request
     * @return top-K most similar document chunks
     */
    VectorSearchResponse search(VectorSearchRequest request);
}
