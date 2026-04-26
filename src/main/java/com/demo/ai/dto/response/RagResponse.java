package com.demo.ai.dto.response;

import com.demo.ai.model.AiProvider;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response for a RAG query.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "RAG query response")
public class RagResponse {

    @Schema(description = "AI-generated answer grounded in retrieved documents")
    private String answer;

    @Schema(description = "Source chunks used to generate the answer")
    private List<SourceChunk> sources;

    @Schema(description = "AI provider used")
    private AiProvider provider;

    @Schema(description = "Timestamp")
    private LocalDateTime timestamp;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Retrieved source chunk")
    public static class SourceChunk {
        private String content;
        private String documentId;
        private double score;
    }
}
