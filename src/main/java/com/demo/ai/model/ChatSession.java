package com.demo.ai.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Persists a multi-turn chat session in MongoDB.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "chat_sessions")
public class ChatSession implements Serializable {

    @Id
    private String id;

    /** Logical session identifier supplied by the client. */
    private String sessionId;

    /** The AI provider used for this session. */
    private AiProvider provider;

    /** Ordered list of turns in this conversation. */
    @Builder.Default
    private List<ChatTurn> turns = new ArrayList<>();

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    // ── Nested record ──────────────────────────────────────────────────────────

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChatTurn implements Serializable {
        private String role;       // "user" | "assistant"
        private String content;
        private LocalDateTime timestamp;
    }
}
