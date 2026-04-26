package com.demo.ai.controller;

import com.demo.ai.dto.request.ChatRequest;
import com.demo.ai.dto.response.ApiErrorResponse;
import com.demo.ai.dto.response.ChatResponse;
import com.demo.ai.model.ChatSession;
import com.demo.ai.service.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * REST controller for Chat / Conversational AI.
 *
 * <p>Endpoints:
 * <ul>
 *   <li>POST /api/v1/chat               – send a message, get a complete reply</li>
 *   <li>POST /api/v1/chat/stream        – SSE streaming response</li>
 *   <li>GET  /api/v1/chat/sessions      – list all persisted sessions</li>
 *   <li>GET  /api/v1/chat/sessions/{id} – get a session by sessionId</li>
 *   <li>DELETE /api/v1/chat/sessions/{id} – delete a session</li>
 * </ul>
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/chat")
@RequiredArgsConstructor
@Tag(name = "Chat AI", description = "Multi-turn conversational AI with OpenAI, Anthropic & Ollama providers")
public class ChatController {

    private final ChatService chatService;


    // ── POST /api/v1/chat ──────────────────────────────────────────────────────

    @PostMapping
    @Operation(
            summary = "Send a chat message",
            description = "Sends a message to the selected AI provider and returns the complete response. " +
                    "Pass `sessionId` to continue an existing conversation.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Successful response",
                            content = @Content(schema = @Schema(implementation = ChatResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error",
                            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
                    @ApiResponse(responseCode = "502", description = "AI provider error",
                            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
            }
    )
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        log.info("POST /api/v1/chat – provider={}, sessionId={}", request.getProvider(), request.getSessionId());
        return ResponseEntity.ok(chatService.chat(request));
    }


    // ── POST /api/v1/chat/stream ───────────────────────────────────────────────

    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(
            summary = "Streaming chat (Server-Sent Events)",
            description = "Returns tokens in real-time as they are produced by the AI model via SSE.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Stream started"),
                    @ApiResponse(responseCode = "400", description = "Validation error")
            }
    )
    public Flux<String> streamChat(@Valid @RequestBody ChatRequest request) {
        log.info("POST /api/v1/chat/stream – provider={}, sessionId={}", request.getProvider(), request.getSessionId());
        return chatService.streamChat(request);
    }


    // ── GET /api/v1/chat/sessions ─────────────────────────────────────────────

    @GetMapping("/sessions")
    @Operation(summary = "List all chat sessions", description = "Returns all conversation sessions stored in MongoDB.")
    public ResponseEntity<List<ChatSession>> getAllSessions() {
        return ResponseEntity.ok(chatService.getAllSessions());
    }


    // ── GET /api/v1/chat/sessions/{sessionId} ─────────────────────────────────

    @GetMapping("/sessions/{sessionId}")
    @Operation(summary = "Get a chat session by ID", description = "Returns the full conversation history for a session.")
    public ResponseEntity<ChatSession> getSession(@PathVariable String sessionId) {
        return ResponseEntity.ok(chatService.getSession(sessionId));
    }


    // ── DELETE /api/v1/chat/sessions/{sessionId} ──────────────────────────────

    @DeleteMapping("/sessions/{sessionId}")
    @Operation(summary = "Delete a chat session", description = "Permanently removes a conversation session from MongoDB.")
    @ApiResponse(responseCode = "204", description = "Session deleted")
    public ResponseEntity<Void> deleteSession(@PathVariable String sessionId) {
        chatService.deleteSession(sessionId);
        return ResponseEntity.noContent().build();
    }
}
