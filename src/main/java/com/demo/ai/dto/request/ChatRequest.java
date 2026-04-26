package com.demo.ai.dto.request;

import com.demo.ai.model.AiProvider;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Request payload for a chat message.
 */
@Data
@Schema(description = "Chat message request")
public class ChatRequest {

    @Schema(description = "Conversation session ID (reuse to continue a conversation)", example = "session-abc-123")
    private String sessionId;

    @NotBlank(message = "Message must not be blank")
    @Size(max = 8000, message = "Message must not exceed 8000 characters")
    @Schema(description = "User message", example = "Explain the concept of RAG in AI.")
    private String message;

    @Schema(description = "AI provider to use", example = "OPENAI", defaultValue = "OPENAI")
    private AiProvider provider = AiProvider.OPENAI;
}
