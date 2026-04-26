package com.demo.ai.dto.request;

import com.demo.ai.model.AiProvider;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Request payload for a RAG (Retrieval Augmented Generation) query.
 */
@Data
@Schema(description = "RAG query request")
public class RagQueryRequest {

    @NotBlank(message = "Question must not be blank")
    @Schema(description = "Question to answer using the knowledge base",
            example = "What are the key findings in the uploaded document?")
    private String question;

    @Min(1)
    @Max(20)
    @Schema(description = "Number of similar document chunks to retrieve", defaultValue = "4", example = "4")
    private int topK = 4;

    @Schema(description = "AI provider to use", example = "OPENAI", defaultValue = "OPENAI")
    private AiProvider provider = AiProvider.OPENAI;
}
