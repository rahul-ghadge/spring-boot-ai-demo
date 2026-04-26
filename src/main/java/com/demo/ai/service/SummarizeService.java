package com.demo.ai.service;

import com.demo.ai.dto.request.SummarizeRequest;
import com.demo.ai.dto.response.SummarizeResponse;

/**
 * Service for text summarization.
 */
public interface SummarizeService {

    /**
     * Summarize the provided text at the requested verbosity level.
     *
     * @param request summarization request
     * @return {@link SummarizeResponse} containing the generated summary
     */
    SummarizeResponse summarize(SummarizeRequest request);
}
