package com.demo.ai.controller;

import com.demo.ai.dto.request.EmbeddingRequest;
import com.demo.ai.dto.request.VectorSearchRequest;
import com.demo.ai.dto.response.ApiErrorResponse;
import com.demo.ai.dto.response.EmbeddingResponse;
import com.demo.ai.dto.response.VectorSearchResponse;
import com.demo.ai.service.EmbeddingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for embeddings and vector similarity search.
 *
 * <p>Endpoints:
 * <ul>
 *   <li>POST /api/v1/embeddings/generate – generate an embedding vector</li>
 *   <li>POST /api/v1/embeddings/search   – semantic similarity search</li>
 * </ul>
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/embeddings")
@RequiredArgsConstructor
@Tag(name = "Embeddings & Vector Search",
        description = "Generate text embeddings (OpenAI text-embedding-3-small) and perform semantic similarity search against MongoDB Atlas")
public class EmbeddingController {

    private final EmbeddingService embeddingService;


    // ── POST /api/v1/embeddings/generate ──────────────────────────────────────

    @PostMapping("/generate")
    @Operation(
            summary = "Generate an embedding vector",
            description = "Converts the input text into a high-dimensional float vector using the OpenAI embedding model.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Embedding generated",
                            content = @Content(schema = @Schema(implementation = EmbeddingResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error",
                            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
            }
    )
    public ResponseEntity<EmbeddingResponse> generateEmbedding(
            @Valid @RequestBody EmbeddingRequest request) {
        log.info("POST /api/v1/embeddings/generate – text length={}", request.getText().length());
        return ResponseEntity.ok(embeddingService.generateEmbedding(request));
    }


    // ── POST /api/v1/embeddings/search ────────────────────────────────────────

    @PostMapping("/search")
    @Operation(
            summary = "Semantic similarity search",
            description = "Embeds the query and searches the MongoDB Atlas vector store for the most semantically similar document chunks.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Search results",
                            content = @Content(schema = @Schema(implementation = VectorSearchResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error",
                            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
            }
    )
    public ResponseEntity<VectorSearchResponse> search(
            @Valid @RequestBody VectorSearchRequest request) {
        log.info("POST /api/v1/embeddings/search – query='{}', topK={}", request.getQuery(), request.getTopK());
        return ResponseEntity.ok(embeddingService.search(request));
    }
}
