package com.demo.ai.dto.request;

import com.demo.ai.model.AiProvider;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Request payload for text summarization.
 */
@Data
@Schema(description = "Text summarization request")
public class SummarizeRequest {

    @NotBlank(message = "Text must not be blank")
    @Size(max = 50000, message = "Text must not exceed 50 000 characters")
    @Schema(description = "The text to summarize", example = "Long article text goes here...")
    private String text;

    @Schema(description = "Desired summary length", example = "MEDIUM", defaultValue = "MEDIUM",
            allowableValues = {"SHORT", "MEDIUM", "DETAILED"})
    private String summaryLength = "MEDIUM";

    @Schema(description = "AI provider to use", example = "OPENAI", defaultValue = "OPENAI")
    private AiProvider provider = AiProvider.OPENAI;
}
