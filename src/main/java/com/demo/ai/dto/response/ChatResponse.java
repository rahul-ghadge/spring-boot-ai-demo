package com.demo.ai.dto.response;

import com.demo.ai.model.AiProvider;
import com.demo.ai.model.ChatSession;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response for a chat completion.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Chat completion response")
public class ChatResponse {

    @Schema(description = "Session ID for continuing the conversation")
    private String sessionId;

    @Schema(description = "AI provider that generated this response")
    private AiProvider provider;

    @Schema(description = "AI-generated reply")
    private String reply;

    @Schema(description = "Full conversation history")
    private List<ChatSession.ChatTurn> history;

    @Schema(description = "Timestamp of the response")
    private LocalDateTime timestamp;
}
