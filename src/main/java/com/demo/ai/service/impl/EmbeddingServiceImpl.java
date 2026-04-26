package com.demo.ai.service.impl;

import com.demo.ai.dto.request.EmbeddingRequest;
import com.demo.ai.dto.request.VectorSearchRequest;
import com.demo.ai.dto.response.EmbeddingResponse;
import com.demo.ai.dto.response.VectorSearchResponse;
import com.demo.ai.exception.AiProviderException;
import com.demo.ai.service.EmbeddingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Implementation of {@link EmbeddingService}.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmbeddingServiceImpl implements EmbeddingService {

    @Qualifier("openAiEmbeddingModel")
    private final EmbeddingModel embeddingModel;   // OpenAI text-embedding-3-small by default
    private final VectorStore vectorStore;

    @Override
    public EmbeddingResponse generateEmbedding(EmbeddingRequest request) {
        log.debug("generateEmbedding() – text length={}", request.getText().length());
        try {
            float[] vector = embeddingModel.embed(request.getText());

            // Convert float[] to List<Double> for JSON serialisation
            List<Double> embedding = new java.util.ArrayList<>(vector.length);
            for (float f : vector) {
                embedding.add((double) f);
            }

            return EmbeddingResponse.builder()
                    .inputText(request.getText())
                    .embedding(embedding)
                    .dimensions(vector.length)
                    .timestamp(LocalDateTime.now())
                    .build();
        } catch (Exception ex) {
            log.error("Embedding generation failed: {}", ex.getMessage(), ex);
            throw new AiProviderException("Embedding generation failed: " + ex.getMessage(), ex);
        }
    }

    @Override
    public VectorSearchResponse search(VectorSearchRequest request) {
        log.debug("search() – query='{}', topK={}", request.getQuery(), request.getTopK());
        try {
            List<Document> docs = vectorStore.similaritySearch(
                    SearchRequest.builder().query(request.getQuery()).topK(request.getTopK()).build()
            );

            List<VectorSearchResponse.SearchResult> results = docs.stream()
                    .map(d -> VectorSearchResponse.SearchResult.builder()
                            .id(d.getId())
                            .content(d.getFormattedContent())
                            .score((double) d.getMetadata().getOrDefault("distance", 0.0))
                            .metadata(d.getMetadata())
                            .build())
                    .toList();

            return VectorSearchResponse.builder()
                    .query(request.getQuery())
                    .results(results)
                    .timestamp(LocalDateTime.now())
                    .build();
        } catch (Exception ex) {
            log.error("Vector search failed: {}", ex.getMessage(), ex);
            throw new AiProviderException("Vector search failed: " + ex.getMessage(), ex);
        }
    }
}
