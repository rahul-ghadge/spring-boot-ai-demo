package com.demo.ai.repository;

import com.demo.ai.model.AiProvider;
import com.demo.ai.model.ChatSession;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for {@link ChatSession} documents.
 */
@Repository
public interface ChatSessionRepository extends MongoRepository<ChatSession, String> {

    Optional<ChatSession> findBySessionId(String sessionId);

    List<ChatSession> findByProvider(AiProvider provider);

    void deleteBySessionId(String sessionId);
}
