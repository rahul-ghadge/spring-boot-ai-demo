package com.demo.ai.util;

import com.demo.ai.exception.AiProviderException;
import com.demo.ai.model.AiProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

/**
 * Utility that resolves the correct {@link ChatClient} for a given {@link AiProvider}.
 */
@Component
@RequiredArgsConstructor
public class ProviderResolver {

    @Qualifier("openAiChatClient")
    private final ChatClient openAiChatClient;

    @Qualifier("anthropicChatClient")
    private final ChatClient anthropicChatClient;

    @Qualifier("ollamaChatClient")
    private final ChatClient ollamaChatClient;

    /**
     * Returns the {@link ChatClient} corresponding to the requested provider.
     *
     * @param provider the AI provider enum value
     * @return the appropriate {@link ChatClient}
     * @throws AiProviderException if the provider is unknown
     */
    public ChatClient resolve(AiProvider provider) {
        if (provider == null) return openAiChatClient;
        return switch (provider) {
            case OPENAI    -> openAiChatClient;
            case ANTHROPIC -> anthropicChatClient;
            case OLLAMA    -> ollamaChatClient;
        };
    }
}
