package com.demo.ai.service.impl;

import com.demo.ai.dto.request.ChatRequest;
import com.demo.ai.dto.response.ChatResponse;
import com.demo.ai.exception.ResourceNotFoundException;
import com.demo.ai.model.AiProvider;
import com.demo.ai.model.ChatSession;
import com.demo.ai.repository.ChatSessionRepository;
import com.demo.ai.service.ChatService;
import com.demo.ai.util.ProviderResolver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Implementation of {@link ChatService}.
 *
 * <p>Conversation history is loaded from MongoDB on each request so the LLM
 * has full context for multi-turn conversations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final ChatSessionRepository sessionRepository;
    private final ProviderResolver providerResolver;

    // ── Public API ─────────────────────────────────────────────────────────────

    @Override
    public ChatResponse chat(ChatRequest request) {
        log.debug("chat() – provider={}, sessionId={}", request.getProvider(), request.getSessionId());

        ChatSession session = resolveOrCreateSession(request.getSessionId(), request.getProvider());

        // Append the new user turn
        session.getTurns().add(ChatSession.ChatTurn.builder()
                .role("user")
                .content(request.getMessage())
                .timestamp(LocalDateTime.now())
                .build());

        // Build Spring AI message list from the session history
        List<Message> messages = buildMessageHistory(session);

        // Call the AI provider
        ChatClient client = providerResolver.resolve(request.getProvider());
        String reply = client.prompt()
                .messages(messages)
                .call()
                .content();

        // Persist assistant reply
        session.getTurns().add(ChatSession.ChatTurn.builder()
                .role("assistant")
                .content(reply)
                .timestamp(LocalDateTime.now())
                .build());

        sessionRepository.save(session);
        log.debug("chat() – saved session {}", session.getSessionId());

        return ChatResponse.builder()
                .sessionId(session.getSessionId())
                .provider(request.getProvider())
                .reply(reply)
                .history(session.getTurns())
                .timestamp(LocalDateTime.now())
                .build();
    }

    @Override
    public Flux<String> streamChat(ChatRequest request) {
        log.debug("streamChat() – provider={}, sessionId={}", request.getProvider(), request.getSessionId());

        ChatSession session = resolveOrCreateSession(request.getSessionId(), request.getProvider());

        session.getTurns().add(ChatSession.ChatTurn.builder()
                .role("user")
                .content(request.getMessage())
                .timestamp(LocalDateTime.now())
                .build());

        List<Message> messages = buildMessageHistory(session);

        ChatClient client = providerResolver.resolve(request.getProvider());

        // Collect the full reply to persist after streaming completes
        StringBuilder fullReply = new StringBuilder();

        return client.prompt()
                .messages(messages)
                .stream()
                .content()
                .doOnNext(fullReply::append)
                .doOnComplete(() -> {
                    session.getTurns().add(ChatSession.ChatTurn.builder()
                            .role("assistant")
                            .content(fullReply.toString())
                            .timestamp(LocalDateTime.now())
                            .build());
                    sessionRepository.save(session);
                    log.debug("streamChat() – session {} saved after stream complete", session.getSessionId());
                });
    }

    @Override
    public List<ChatSession> getAllSessions() {
        return sessionRepository.findAll();
    }

    @Override
    public ChatSession getSession(String sessionId) {
        return sessionRepository.findBySessionId(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("ChatSession", "sessionId", sessionId));
    }

    @Override
    public void deleteSession(String sessionId) {
        if (sessionRepository.findBySessionId(sessionId).isEmpty()) {
            throw new ResourceNotFoundException("ChatSession", "sessionId", sessionId);
        }
        sessionRepository.deleteBySessionId(sessionId);
        log.info("deleteSession() – deleted session {}", sessionId);
    }

    // ── Private helpers ────────────────────────────────────────────────────────

    private ChatSession resolveOrCreateSession(String sessionId, AiProvider provider) {
        if (sessionId != null && !sessionId.isBlank()) {
            return sessionRepository.findBySessionId(sessionId)
                    .orElseGet(() -> createNewSession(sessionId, provider));
        }
        return createNewSession(UUID.randomUUID().toString(), provider);
    }

    private ChatSession createNewSession(String sessionId, AiProvider provider) {
        ChatSession session = ChatSession.builder()
                .sessionId(sessionId)
                .provider(provider != null ? provider : AiProvider.OPENAI)
                .turns(new ArrayList<>())
                .build();
        return sessionRepository.save(session);
    }

    private List<Message> buildMessageHistory(ChatSession session) {
        return session.getTurns().stream()
                .map(turn -> (Message) switch (turn.getRole()) {
                    case "user"      -> new UserMessage(turn.getContent());
                    case "assistant" -> new AssistantMessage(turn.getContent());
                    default          -> new UserMessage(turn.getContent());
                })
                .toList();
    }
}
