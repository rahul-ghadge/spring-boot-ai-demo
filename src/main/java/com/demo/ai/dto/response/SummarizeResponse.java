package com.demo.ai.dto.response;

import com.demo.ai.model.AiProvider;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response containing the generated summary.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Text summarization response")
public class SummarizeResponse {

    @Schema(description = "Generated summary")
    private String summary;

    @Schema(description = "Original text character count")
    private int originalLength;

    @Schema(description = "Summary character count")
    private int summaryLength;

    @Schema(description = "AI provider that generated the summary")
    private AiProvider provider;

    @Schema(description = "Timestamp")
    private LocalDateTime timestamp;
}
