package com.demo.ai.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI 3 / Swagger UI configuration.
 */
@Configuration
public class OpenApiConfig {

    @Value("${server.port:8080}")
    private String serverPort;

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(apiInfo())
                .servers(List.of(
                        new Server().url("http://localhost:" + serverPort).description("Local Development Server")
                ))
                .addSecurityItem(new SecurityRequirement().addList("Bearer Authentication"))
                .components(new Components()
                        .addSecuritySchemes("Bearer Authentication", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }

    private Info apiInfo() {
        return new Info()
                .title("Spring Boot AI Demo API")
                .description("""
                        Enterprise-grade Spring Boot AI Demo Application.
                        
                        Supported AI features:
                        - **Chat / Conversational AI** – multi-turn conversations with OpenAI, Anthropic & Ollama
                        - **Text Summarization** – summarize any text using LLMs
                        - **RAG (Retrieval Augmented Generation)** – upload documents and query them
                        - **Image Analysis** – vision/image understanding via GPT-4o
                        - **Embeddings & Vector Search** – MongoDB Atlas vector store
                        - **Streaming** – real-time token streaming via Server-Sent Events
                        """)
                .version("1.0.0")
                .contact(new Contact()
                        .name("AI Demo Team")
                        .email("team@demo.com")
                        .url("https://github.com/rahul-ghadge/spring-boot-ai-demo"))
                .license(new License()
                        .name("Apache 2.0")
                        .url("https://www.apache.org/licenses/LICENSE-2.0"));
    }
}
