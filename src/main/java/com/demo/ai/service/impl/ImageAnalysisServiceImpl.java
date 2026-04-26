package com.demo.ai.service.impl;

import com.demo.ai.dto.response.ImageAnalysisResponse;
import com.demo.ai.exception.AiProviderException;
import com.demo.ai.service.ImageAnalysisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.content.Media;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeType;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.multipart.MultipartFile;

import java.net.MalformedURLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Implementation of {@link ImageAnalysisService} using GPT-4o vision capabilities.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ImageAnalysisServiceImpl implements ImageAnalysisService {

    @Qualifier("openAiChatClient")
    private final ChatClient openAiChatClient;

    @Override
    public ImageAnalysisResponse analyzeImage(MultipartFile image, String prompt) {
        log.debug("analyzeImage() – file={}, prompt='{}'", image.getOriginalFilename(), prompt);

        try {
            String mimeTypeStr = image.getContentType() != null
                    ? image.getContentType()
                    : "image/jpeg";
            MimeType mimeType = MimeTypeUtils.parseMimeType(mimeTypeStr);
            byte[] bytes = image.getBytes();

            Media media = new Media(mimeType, new ByteArrayResource(bytes));

            UserMessage userMessage = new UserMessage(
                    prompt != null && !prompt.isBlank() ? prompt : "Describe this image in detail." + List.of(media)
            );

            String analysis = openAiChatClient.prompt()
                    .messages(List.of(userMessage))
                    .call()
                    .content();

            return ImageAnalysisResponse.builder()
                    .analysis(analysis)
                    .prompt(prompt)
                    .timestamp(LocalDateTime.now())
                    .build();

        } catch (Exception ex) {
            log.error("Image analysis failed: {}", ex.getMessage(), ex);
            throw new AiProviderException("Image analysis failed: " + ex.getMessage(), ex);
        }
    }

    @Override
    public ImageAnalysisResponse analyzeImageByUrl(String imageUrl, String prompt) {
        log.debug("analyzeImageByUrl() – url={}, prompt='{}'", imageUrl, prompt);

        try {
            UrlResource urlResource = new UrlResource(imageUrl);
            Media media = new Media(MimeTypeUtils.IMAGE_JPEG, urlResource);

            UserMessage userMessage = new UserMessage(
                    prompt != null && !prompt.isBlank() ? prompt : "Describe this image in detail." + List.of(media)
            );

            String analysis = openAiChatClient.prompt()
                    .messages(List.of(userMessage))
                    .call()
                    .content();

            return ImageAnalysisResponse.builder()
                    .analysis(analysis)
                    .prompt(prompt)
                    .timestamp(LocalDateTime.now())
                    .build();

        } catch (MalformedURLException ex) {
            throw new IllegalArgumentException("Invalid image URL: " + imageUrl, ex);
        } catch (Exception ex) {
            log.error("Image URL analysis failed: {}", ex.getMessage(), ex);
            throw new AiProviderException("Image analysis failed: " + ex.getMessage(), ex);
        }
    }
}
