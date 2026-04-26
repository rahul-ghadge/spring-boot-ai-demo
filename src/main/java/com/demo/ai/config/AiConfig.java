package com.demo.ai.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.anthropic.AnthropicChatModel;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Configures ChatClient beans for each AI provider.
 *
 * <p>Use {@code @Qualifier} to inject a specific provider in your service:
 * <pre>
 *   {@literal @}Autowired {@literal @}Qualifier("openAiChatClient") ChatClient openAiClient;
 *   {@literal @}Autowired {@literal @}Qualifier("anthropicChatClient") ChatClient anthropicClient;
 *   {@literal @}Autowired {@literal @}Qualifier("ollamaChatClient")   ChatClient ollamaClient;
 * </pre>
 */
@Configuration
public class AiConfig {

    /**
     * OpenAI ChatClient (GPT-4o) – primary/default.
     */
    @Bean
    @Primary
    @Qualifier("openAiChatClient")
    public ChatClient openAiChatClient(OpenAiChatModel openAiChatModel) {
        return ChatClient.builder(openAiChatModel)
                .defaultSystem("""
                        You are a helpful, accurate, and concise AI assistant.
                        Always respond in well-structured markdown unless instructed otherwise.
                        If you are unsure about something, say so rather than guessing.
                        """)
                .build();
    }

    /**
     * Anthropic ChatClient (Claude).
     */
    @Bean
    @Qualifier("anthropicChatClient")
    public ChatClient anthropicChatClient(AnthropicChatModel anthropicChatModel) {
        return ChatClient.builder(anthropicChatModel)
                .defaultSystem("""
                        You are Claude, a helpful and harmless AI assistant created by Anthropic.
                        Be concise, accurate, and thoughtful in your responses.
                        """)
                .build();
    }

    /**
     * Ollama ChatClient (local LLM – llama3.2 by default).
     */
    @Bean
    @Qualifier("ollamaChatClient")
    public ChatClient ollamaChatClient(OllamaChatModel ollamaChatModel) {
        return ChatClient.builder(ollamaChatModel)
                .defaultSystem("You are a helpful local AI assistant running on Ollama.")
                .build();
    }
}
