//package com.demo.ai.service;
//
//import com.demo.ai.dto.request.ChatRequest;
//import com.demo.ai.dto.response.ChatResponse;
//import com.demo.ai.exception.ResourceNotFoundException;
//import com.demo.ai.model.AiProvider;
//import com.demo.ai.model.ChatSession;
//import com.demo.ai.repository.ChatSessionRepository;
//import com.demo.ai.service.impl.ChatServiceImpl;
//import com.demo.ai.util.ProviderResolver;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.ai.chat.client.ChatClient;
//
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Optional;
//
//import static org.assertj.core.api.Assertions.assertThat;
//import static org.assertj.core.api.Assertions.assertThatThrownBy;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.ArgumentMatchers.anyString;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//@DisplayName("ChatServiceImpl Tests")
//class ChatServiceImplTest {
//
//    @Mock
//    private ChatSessionRepository sessionRepository;
//
//    @Mock
//    private ProviderResolver providerResolver;
//
//    @Mock
//    private ChatClient chatClient;
//
//    @Mock
//    private ChatClient.ChatClientRequestSpec requestSpec;
//
//    @Mock
//    private ChatClient.CallResponseSpec callSpec;
//
//    @InjectMocks
//    private ChatServiceImpl chatService;
//
//    private ChatSession existingSession;
//
//    @BeforeEach
//    void setUp() {
//        existingSession = ChatSession.builder()
//                .id("mongo-id-1")
//                .sessionId("session-1")
//                .provider(AiProvider.OPENAI)
//                .turns(new ArrayList<>())
//                .build();
//    }
//
//    // ── chat() ────────────────────────────────────────────────────────────────
//
//    @Test
//    @DisplayName("chat() – new session is created when sessionId is null")
//    void chat_shouldCreateNewSession() {
//        ChatRequest request = new ChatRequest();
//        request.setMessage("Hello AI!");
//        request.setProvider(AiProvider.OPENAI);
//
//        when(sessionRepository.save(any(ChatSession.class))).thenReturn(existingSession);
//        when(providerResolver.resolve(AiProvider.OPENAI)).thenReturn(chatClient);
//        when(chatClient.prompt()).thenReturn(requestSpec);
//        when(requestSpec.messages(anyList())).thenReturn(requestSpec);
//        when(requestSpec.call()).thenReturn(callSpec);
//        when(callSpec.content()).thenReturn("Hello! How can I help?");
//
//        ChatResponse response = chatService.chat(request);
//
//        assertThat(response).isNotNull();
//        assertThat(response.getReply()).isEqualTo("Hello! How can I help?");
//        verify(sessionRepository, atLeastOnce()).save(any(ChatSession.class));
//    }
//
//    @Test
//    @DisplayName("chat() – existing session history is reused")
//    void chat_shouldReuseExistingSession() {
//        ChatRequest request = new ChatRequest();
//        request.setMessage("Follow-up question");
//        request.setSessionId("session-1");
//        request.setProvider(AiProvider.OPENAI);
//
//        when(sessionRepository.findBySessionId("session-1")).thenReturn(Optional.of(existingSession));
//        when(sessionRepository.save(any(ChatSession.class))).thenReturn(existingSession);
//        when(providerResolver.resolve(AiProvider.OPENAI)).thenReturn(chatClient);
//        when(chatClient.prompt()).thenReturn(requestSpec);
//        when(requestSpec.messages(anyList())).thenReturn(requestSpec);
//        when(requestSpec.call()).thenReturn(callSpec);
//        when(callSpec.content()).thenReturn("Continuing the conversation...");
//
//        ChatResponse response = chatService.chat(request);
//
//        assertThat(response.getSessionId()).isEqualTo("session-1");
//        verify(sessionRepository).findBySessionId("session-1");
//    }
//
//    // ── getSession() ──────────────────────────────────────────────────────────
//
//    @Test
//    @DisplayName("getSession() – returns session when found")
//    void getSession_shouldReturnSession() {
//        when(sessionRepository.findBySessionId("session-1")).thenReturn(Optional.of(existingSession));
//
//        ChatSession result = chatService.getSession("session-1");
//
//        assertThat(result).isNotNull();
//        assertThat(result.getSessionId()).isEqualTo("session-1");
//    }
//
//    @Test
//    @DisplayName("getSession() – throws ResourceNotFoundException when not found")
//    void getSession_shouldThrowWhenNotFound() {
//        when(sessionRepository.findBySessionId("unknown")).thenReturn(Optional.empty());
//
//        assertThatThrownBy(() -> chatService.getSession("unknown"))
//                .isInstanceOf(ResourceNotFoundException.class)
//                .hasMessageContaining("unknown");
//    }
//
//    // ── getAllSessions() ──────────────────────────────────────────────────────
//
//    @Test
//    @DisplayName("getAllSessions() – returns all sessions")
//    void getAllSessions_shouldReturnList() {
//        when(sessionRepository.findAll()).thenReturn(List.of(existingSession));
//
//        List<ChatSession> sessions = chatService.getAllSessions();
//
//        assertThat(sessions).hasSize(1);
//        assertThat(sessions.get(0).getSessionId()).isEqualTo("session-1");
//    }
//
//    // ── deleteSession() ───────────────────────────────────────────────────────
//
//    @Test
//    @DisplayName("deleteSession() – deletes when session exists")
//    void deleteSession_shouldDeleteWhenExists() {
//        when(sessionRepository.findBySessionId("session-1")).thenReturn(Optional.of(existingSession));
//        doNothing().when(sessionRepository).deleteBySessionId("session-1");
//
//        chatService.deleteSession("session-1");
//
//        verify(sessionRepository).deleteBySessionId("session-1");
//    }
//
//    @Test
//    @DisplayName("deleteSession() – throws ResourceNotFoundException when not found")
//    void deleteSession_shouldThrowWhenNotFound() {
//        when(sessionRepository.findBySessionId("ghost")).thenReturn(Optional.empty());
//
//        assertThatThrownBy(() -> chatService.deleteSession("ghost"))
//                .isInstanceOf(ResourceNotFoundException.class);
//    }
//}
