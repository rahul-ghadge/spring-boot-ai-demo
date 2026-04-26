package com.demo.ai.service.impl;

import com.demo.ai.dto.request.SummarizeRequest;
import com.demo.ai.dto.response.SummarizeResponse;
import com.demo.ai.exception.AiProviderException;
import com.demo.ai.service.SummarizeService;
import com.demo.ai.util.ProviderResolver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Implementation of {@link SummarizeService}.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SummarizeServiceImpl implements SummarizeService {

    private final ProviderResolver providerResolver;

    private static final String SUMMARIZE_PROMPT_TEMPLATE = """
            Please summarize the following text.

            Summary length: {length}
              - SHORT    = 1-2 sentences, max 50 words
              - MEDIUM   = 1 paragraph, max 150 words
              - DETAILED = multiple paragraphs, max 400 words

            Respond ONLY with the summary. Do not include any preamble.

            ---
            {text}
            ---
            """;

    @Override
    public SummarizeResponse summarize(SummarizeRequest request) {
        log.debug("summarize() – provider={}, length={}, chars={}",
                request.getProvider(), request.getSummaryLength(), request.getText().length());

        String prompt = SUMMARIZE_PROMPT_TEMPLATE
                .replace("{length}", request.getSummaryLength())
                .replace("{text}", request.getText());

        ChatClient client = providerResolver.resolve(request.getProvider());
        String summary;
        try {
            summary = client.prompt()
                    .user(prompt)
                    .call()
                    .content();
        } catch (Exception ex) {
            log.error("Summarization failed: {}", ex.getMessage(), ex);
            throw new AiProviderException("Summarization failed: " + ex.getMessage(), ex);
        }

        return SummarizeResponse.builder()
                .summary(summary)
                .originalLength(request.getText().length())
                .summaryLength(summary != null ? summary.length() : 0)
                .provider(request.getProvider())
                .timestamp(LocalDateTime.now())
                .build();
    }
}
