//package com.demo.ai.controller;
//
//import com.demo.ai.dto.request.ChatRequest;
//import com.demo.ai.dto.response.ChatResponse;
//import com.demo.ai.model.AiProvider;
//import com.demo.ai.model.ChatSession;
//import com.demo.ai.service.ChatService;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Test;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
//import org.springframework.boot.test.mock.mockito.MockBean;
//import org.springframework.http.MediaType;
//import org.springframework.test.web.servlet.MockMvc;
//import org.springframework.context.annotation.ComponentScan;
//import org.springframework.context.annotation.FilterType;
//import org.springframework.stereotype.Repository;
//
//import java.time.LocalDateTime;
//import java.util.List;
//
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.doNothing;
//import static org.mockito.Mockito.when;
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
//
//@WebMvcTest(controllers = ChatController.class, excludeAutoConfiguration = {org.springframework.boot.autoconfigure.mongo.MongoAutoConfiguration.class, org.springframework.boot.autoconfigure.data.mongo.MongoDataAutoConfiguration.class}, excludeFilters = @ComponentScan.Filter(type = FilterType.ANNOTATION, classes = Repository.class))
//@DisplayName("ChatController Tests")
//class ChatControllerTest {
//
//    @Autowired
//    private MockMvc mockMvc;
//
//    @Autowired
//    private ObjectMapper objectMapper;
//
//    @MockBean
//    private ChatService chatService;
//
//    // ── POST /api/v1/chat ──────────────────────────────────────────────────────
//
//    @Test
//    @DisplayName("POST /api/v1/chat – should return 200 with ChatResponse")
//    void chat_shouldReturn200() throws Exception {
//        ChatRequest request = new ChatRequest();
//        request.setMessage("Hello!");
//        request.setProvider(AiProvider.OPENAI);
//
//        ChatResponse response = ChatResponse.builder()
//                .sessionId("session-1")
//                .provider(AiProvider.OPENAI)
//                .reply("Hello! How can I help you?")
//                .history(List.of())
//                .timestamp(LocalDateTime.now())
//                .build();
//
//        when(chatService.chat(any(ChatRequest.class))).thenReturn(response);
//
//        mockMvc.perform(post("/api/v1/chat")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.sessionId").value("session-1"))
//                .andExpect(jsonPath("$.reply").value("Hello! How can I help you?"))
//                .andExpect(jsonPath("$.provider").value("OPENAI"));
//    }
//
//    @Test
//    @DisplayName("POST /api/v1/chat – should return 400 when message is blank")
//    void chat_shouldReturn400WhenMessageBlank() throws Exception {
//        ChatRequest request = new ChatRequest();
//        request.setMessage(""); // blank – should fail validation
//
//        mockMvc.perform(post("/api/v1/chat")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isBadRequest())
//                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"));
//    }
//
//    // ── GET /api/v1/chat/sessions ─────────────────────────────────────────────
//
//    @Test
//    @DisplayName("GET /api/v1/chat/sessions – should return 200 with list")
//    void getAllSessions_shouldReturn200() throws Exception {
//        ChatSession session = ChatSession.builder()
//                .sessionId("session-1")
//                .provider(AiProvider.OPENAI)
//                .turns(List.of())
//                .build();
//
//        when(chatService.getAllSessions()).thenReturn(List.of(session));
//
//        mockMvc.perform(get("/api/v1/chat/sessions"))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$[0].sessionId").value("session-1"));
//    }
//
//    // ── DELETE /api/v1/chat/sessions/{sessionId} ──────────────────────────────
//
//    @Test
//    @DisplayName("DELETE /api/v1/chat/sessions/{id} – should return 204")
//    void deleteSession_shouldReturn204() throws Exception {
//        doNothing().when(chatService).deleteSession("session-1");
//
//        mockMvc.perform(delete("/api/v1/chat/sessions/session-1"))
//                .andExpect(status().isNoContent());
//    }
//}
