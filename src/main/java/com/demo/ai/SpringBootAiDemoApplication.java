package com.demo.ai;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

/**
 * Entry point for the Spring Boot AI Demo Application.
 *
 * <p>Features exposed via REST APIs:
 * <ul>
 *     <li>Chat / Conversational AI (OpenAI, Anthropic, Ollama)</li>
 *     <li>Text Summarization</li>
 *     <li>RAG – Retrieval Augmented Generation</li>
 *     <li>Image Analysis (Vision)</li>
 *     <li>Embeddings &amp; Vector Search (MongoDB Atlas Vector Store)</li>
 *     <li>Streaming responses (Server-Sent Events)</li>
 * </ul>
 */
@Slf4j
@SpringBootApplication
@EnableMongoRepositories
public class SpringBootAiDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringBootAiDemoApplication.class, args);
        log.info("========================================================");
        log.info("  Spring Boot AI Demo Application started successfully  ");
        log.info("  Swagger UI : http://localhost:8080/swagger-ui.html    ");
        log.info("  Actuator   : http://localhost:8080/actuator           ");
        log.info("========================================================");
    }
}
