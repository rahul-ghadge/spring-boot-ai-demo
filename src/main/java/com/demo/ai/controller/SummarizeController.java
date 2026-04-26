package com.demo.ai.controller;

import com.demo.ai.dto.request.SummarizeRequest;
import com.demo.ai.dto.response.ApiErrorResponse;
import com.demo.ai.dto.response.SummarizeResponse;
import com.demo.ai.service.SummarizeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for text summarization.
 *
 * <p>Endpoints:
 * <ul>
 *   <li>POST /api/v1/summarize – summarize text using an LLM</li>
 * </ul>
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/summarize")
@RequiredArgsConstructor
@Tag(name = "Summarization", description = "AI-powered text summarization at SHORT / MEDIUM / DETAILED verbosity")
public class SummarizeController {

    private final SummarizeService summarizeService;

    @PostMapping
    @Operation(
            summary = "Summarize text",
            description = "Summarizes the provided text. Control verbosity with `summaryLength`: SHORT (≤50 words), MEDIUM (≤150 words), DETAILED (≤400 words).",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Summary generated",
                            content = @Content(schema = @Schema(implementation = SummarizeResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error",
                            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
                    @ApiResponse(responseCode = "502", description = "AI provider error",
                            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
            }
    )
    public ResponseEntity<SummarizeResponse> summarize(@Valid @RequestBody SummarizeRequest request) {
        log.info("POST /api/v1/summarize – provider={}, length={}, chars={}",
                request.getProvider(), request.getSummaryLength(), request.getText().length());
        return ResponseEntity.ok(summarizeService.summarize(request));
    }
}
