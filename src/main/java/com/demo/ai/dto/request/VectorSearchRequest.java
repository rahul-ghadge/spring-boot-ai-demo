package com.demo.ai.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Request for semantic similarity search against the vector store.
 */
@Data
@Schema(description = "Vector similarity search request")
public class VectorSearchRequest {

    @NotBlank(message = "Query must not be blank")
    @Schema(description = "Natural language query", example = "machine learning performance metrics")
    private String query;

    @Min(1)
    @Max(50)
    @Schema(description = "Maximum number of results to return", defaultValue = "5", example = "5")
    private int topK = 5;
}
