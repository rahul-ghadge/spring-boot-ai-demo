package com.demo.ai.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Request to generate an embedding vector for a piece of text.
 */
@Data
@Schema(description = "Embedding generation request")
public class EmbeddingRequest {

    @NotBlank(message = "Text must not be blank")
    @Schema(description = "Text to embed", example = "Spring Boot is a great framework.")
    private String text;
}
