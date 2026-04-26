package com.demo.ai.controller;

import com.demo.ai.dto.request.RagQueryRequest;
import com.demo.ai.dto.response.ApiErrorResponse;
import com.demo.ai.dto.response.RagResponse;
import com.demo.ai.model.KnowledgeDocument;
import com.demo.ai.service.RagService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * REST controller for Retrieval Augmented Generation (RAG).
 *
 * <p>Endpoints:
 * <ul>
 *   <li>POST /api/v1/rag/documents          – upload and ingest a document</li>
 *   <li>GET  /api/v1/rag/documents          – list ingested documents</li>
 *   <li>DELETE /api/v1/rag/documents/{id}   – delete a document record</li>
 *   <li>POST /api/v1/rag/query              – ask a question against the knowledge base</li>
 * </ul>
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/rag")
@RequiredArgsConstructor
@Tag(name = "RAG – Retrieval Augmented Generation",
        description = "Upload documents to the knowledge base and query them with AI-powered answers")
public class RagController {

    private final RagService ragService;


    // ── POST /api/v1/rag/documents ─────────────────────────────────────────────

    @PostMapping(value = "/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(
            summary = "Ingest a document into the knowledge base",
            description = "Parses, chunks, embeds, and stores the document in the MongoDB Atlas vector store. " +
                    "Supported formats: PDF, DOCX, TXT, HTML, and other Tika-compatible formats.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Document ingested",
                            content = @Content(schema = @Schema(implementation = KnowledgeDocument.class))),
                    @ApiResponse(responseCode = "400", description = "Invalid file",
                            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
                    @ApiResponse(responseCode = "502", description = "Ingestion error",
                            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
            }
    )
    public ResponseEntity<KnowledgeDocument> ingestDocument(
            @RequestParam("file") MultipartFile file) {
        log.info("POST /api/v1/rag/documents – file={}, size={} bytes",
                file.getOriginalFilename(), file.getSize());
        KnowledgeDocument doc = ragService.ingestDocument(file);
        return ResponseEntity.status(HttpStatus.CREATED).body(doc);
    }


    // ── GET /api/v1/rag/documents ──────────────────────────────────────────────

    @GetMapping("/documents")
    @Operation(summary = "List all ingested documents",
            description = "Returns metadata for all documents in the knowledge base.")
    public ResponseEntity<List<KnowledgeDocument>> listDocuments() {
        return ResponseEntity.ok(ragService.listDocuments());
    }


    // ── DELETE /api/v1/rag/documents/{id} ─────────────────────────────────────

    @DeleteMapping("/documents/{documentId}")
    @Operation(summary = "Delete a document record",
            description = "Removes the document metadata record. Note: vectors in the vector store are not deleted by this operation.")
    @ApiResponse(responseCode = "204", description = "Document record deleted")
    public ResponseEntity<Void> deleteDocument(@PathVariable String documentId) {
        ragService.deleteDocument(documentId);
        return ResponseEntity.noContent().build();
    }


    // ── POST /api/v1/rag/query ─────────────────────────────────────────────────

    @PostMapping("/query")
    @Operation(
            summary = "Query the knowledge base (RAG)",
            description = "Retrieves the most similar document chunks and uses the LLM to generate a grounded answer.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Answer generated",
                            content = @Content(schema = @Schema(implementation = RagResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error",
                            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
                    @ApiResponse(responseCode = "502", description = "AI provider error",
                            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
            }
    )
    public ResponseEntity<RagResponse> query(@Valid @RequestBody RagQueryRequest request) {
        log.info("POST /api/v1/rag/query – question='{}', topK={}, provider={}",
                request.getQuestion(), request.getTopK(), request.getProvider());
        return ResponseEntity.ok(ragService.query(request));
    }
}
