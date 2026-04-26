package com.demo.ai.controller;

import com.demo.ai.dto.response.ApiErrorResponse;
import com.demo.ai.dto.response.ImageAnalysisResponse;
import com.demo.ai.service.ImageAnalysisService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * REST controller for image analysis (vision) using GPT-4o.
 *
 * <p>Endpoints:
 * <ul>
 *   <li>POST /api/v1/images/analyze     – upload an image for analysis</li>
 *   <li>POST /api/v1/images/analyze-url – analyse an image by public URL</li>
 * </ul>
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/images")
@RequiredArgsConstructor
@Tag(name = "Image Analysis (Vision)", description = "GPT-4o powered image understanding – upload a file or provide a URL")
public class ImageAnalysisController {

    private final ImageAnalysisService imageAnalysisService;


    // ── POST /api/v1/images/analyze ───────────────────────────────────────────

    @PostMapping(value = "/analyze", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(
            summary = "Analyse an uploaded image",
            description = "Uploads an image (JPEG, PNG, WEBP, GIF) and asks GPT-4o to answer the provided prompt about it.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Analysis completed",
                            content = @Content(schema = @Schema(implementation = ImageAnalysisResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Invalid request",
                            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
                    @ApiResponse(responseCode = "502", description = "AI provider error",
                            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
            }
    )
    public ResponseEntity<ImageAnalysisResponse> analyzeImage(
            @RequestParam("image") MultipartFile image,
            @RequestParam(value = "prompt", defaultValue = "Describe this image in detail.") String prompt) {

        log.info("POST /api/v1/images/analyze – file={}, size={} bytes, prompt='{}'",
                image.getOriginalFilename(), image.getSize(), prompt);
        return ResponseEntity.ok(imageAnalysisService.analyzeImage(image, prompt));
    }


    // ── POST /api/v1/images/analyze-url ──────────────────────────────────────

    @PostMapping("/analyze-url")
    @Operation(
            summary = "Analyse an image by URL",
            description = "Fetches a publicly accessible image and asks GPT-4o to answer the provided prompt.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Analysis completed",
                            content = @Content(schema = @Schema(implementation = ImageAnalysisResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Invalid URL",
                            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
            }
    )
    public ResponseEntity<ImageAnalysisResponse> analyzeImageByUrl(
            @RequestParam("imageUrl") String imageUrl,
            @RequestParam(value = "prompt", defaultValue = "Describe this image in detail.") String prompt) {

        log.info("POST /api/v1/images/analyze-url – url={}, prompt='{}'", imageUrl, prompt);
        return ResponseEntity.ok(imageAnalysisService.analyzeImageByUrl(imageUrl, prompt));
    }
}
