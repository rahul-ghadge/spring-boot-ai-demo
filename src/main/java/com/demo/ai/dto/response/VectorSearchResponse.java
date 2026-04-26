package com.demo.ai.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response for a vector similarity search.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Vector search results")
public class VectorSearchResponse {

    @Schema(description = "Original query")
    private String query;

    @Schema(description = "Top matching document chunks")
    private List<SearchResult> results;

    @Schema(description = "Timestamp")
    private LocalDateTime timestamp;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "A single search result")
    public static class SearchResult {
        private String id;
        private String content;
        private double score;
        private java.util.Map<String, Object> metadata;
    }
}
