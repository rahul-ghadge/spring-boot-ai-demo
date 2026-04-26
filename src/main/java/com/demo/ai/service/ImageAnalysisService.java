package com.demo.ai.service;

import com.demo.ai.dto.response.ImageAnalysisResponse;
import org.springframework.web.multipart.MultipartFile;

/**
 * Service for image analysis (vision) using GPT-4o.
 */
public interface ImageAnalysisService {

    /**
     * Analyse an uploaded image and answer the given prompt about it.
     *
     * @param image  uploaded image file
     * @param prompt question or instruction about the image
     * @return {@link ImageAnalysisResponse} with the AI description/answer
     */
    ImageAnalysisResponse analyzeImage(MultipartFile image, String prompt);

    /**
     * Analyse an image referenced by a publicly accessible URL.
     *
     * @param imageUrl public image URL
     * @param prompt   question or instruction about the image
     * @return {@link ImageAnalysisResponse}
     */
    ImageAnalysisResponse analyzeImageByUrl(String imageUrl, String prompt);
}
