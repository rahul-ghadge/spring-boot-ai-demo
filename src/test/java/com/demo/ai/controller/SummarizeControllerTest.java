//package com.demo.ai.controller;
//
//import com.demo.ai.dto.request.SummarizeRequest;
//import com.demo.ai.dto.response.SummarizeResponse;
//import com.demo.ai.model.AiProvider;
//import com.demo.ai.service.SummarizeService;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Test;
//import org.mockito.Mock;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
//import org.springframework.http.MediaType;
//import org.springframework.test.web.servlet.MockMvc;
//
//import java.time.LocalDateTime;
//
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.when;
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
//
//@WebMvcTest(SummarizeController.class)
//@DisplayName("SummarizeController Tests")
//class SummarizeControllerTest {
//
//    @Autowired
//    private MockMvc mockMvc;
//
//    @Autowired
//    private ObjectMapper objectMapper;
//
//    @Mock
//    private SummarizeService summarizeService;
//
//    @Test
//    @DisplayName("POST /api/v1/summarize – should return 200 with summary")
//    void summarize_shouldReturn200() throws Exception {
//        SummarizeRequest request = new SummarizeRequest();
//        request.setText("Spring Boot is a framework that simplifies the development of Java applications.");
//        request.setSummaryLength("SHORT");
//        request.setProvider(AiProvider.OPENAI);
//
//        SummarizeResponse response = SummarizeResponse.builder()
//                .summary("Spring Boot simplifies Java application development.")
//                .originalLength(request.getText().length())
//                .summaryLength(51)
//                .provider(AiProvider.OPENAI)
//                .timestamp(LocalDateTime.now())
//                .build();
//
//        when(summarizeService.summarize(any(SummarizeRequest.class))).thenReturn(response);
//
//        mockMvc.perform(post("/api/v1/summarize")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.summary").value("Spring Boot simplifies Java application development."))
//                .andExpect(jsonPath("$.provider").value("OPENAI"));
//    }
//
//    @Test
//    @DisplayName("POST /api/v1/summarize – should return 400 when text is blank")
//    void summarize_shouldReturn400WhenTextBlank() throws Exception {
//        SummarizeRequest request = new SummarizeRequest();
//        request.setText("");
//
//        mockMvc.perform(post("/api/v1/summarize")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isBadRequest())
//                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"));
//    }
//}
