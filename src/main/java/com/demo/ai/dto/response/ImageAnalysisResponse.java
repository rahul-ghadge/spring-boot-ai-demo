package com.demo.ai.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response from image analysis (vision).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Image analysis response")
public class ImageAnalysisResponse {

    @Schema(description = "AI-generated description or answer about the image")
    private String analysis;

    @Schema(description = "Prompt / question that was asked about the image")
    private String prompt;

    @Schema(description = "Timestamp")
    private LocalDateTime timestamp;
}
