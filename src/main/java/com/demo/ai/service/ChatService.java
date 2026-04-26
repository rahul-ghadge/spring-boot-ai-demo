package com.demo.ai.service;

import com.demo.ai.dto.request.ChatRequest;
import com.demo.ai.dto.response.ChatResponse;
import com.demo.ai.model.ChatSession;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * Service for chat / conversational AI operations.
 */
public interface ChatService {

    /**
     * Send a message and receive a complete (non-streaming) reply.
     *
     * @param request chat request containing message, sessionId, and provider
     * @return {@link ChatResponse} with AI reply and updated conversation history
     */
    ChatResponse chat(ChatRequest request);

    /**
     * Send a message and receive a streaming reply via reactive Flux.
     *
     * @param request chat request
     * @return Flux of token strings as they are produced
     */
    Flux<String> streamChat(ChatRequest request);

    /**
     * Retrieve all chat sessions stored in MongoDB.
     *
     * @return list of all sessions
     */
    List<ChatSession> getAllSessions();

    /**
     * Retrieve a single session by its logical session ID.
     *
     * @param sessionId the session identifier
     * @return the {@link ChatSession}
     */
    ChatSession getSession(String sessionId);

    /**
     * Delete a chat session by its logical session ID.
     *
     * @param sessionId the session identifier
     */
    void deleteSession(String sessionId);
}
