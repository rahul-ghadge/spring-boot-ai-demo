package com.demo.ai.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response containing an embedding vector.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Embedding vector response")
public class EmbeddingResponse {

    @Schema(description = "Input text that was embedded")
    private String inputText;

    @Schema(description = "Embedding vector (list of floats)")
    private List<Double> embedding;

    @Schema(description = "Vector dimensionality")
    private int dimensions;

    @Schema(description = "Timestamp")
    private LocalDateTime timestamp;
}
