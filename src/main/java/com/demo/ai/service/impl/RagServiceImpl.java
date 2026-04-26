package com.demo.ai.service.impl;

import com.demo.ai.dto.request.RagQueryRequest;
import com.demo.ai.dto.response.RagResponse;
import com.demo.ai.exception.AiProviderException;
import com.demo.ai.exception.ResourceNotFoundException;
import com.demo.ai.model.KnowledgeDocument;
import com.demo.ai.repository.KnowledgeDocumentRepository;
import com.demo.ai.service.RagService;
import com.demo.ai.util.ProviderResolver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.ExtractedTextFormatter;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Implementation of {@link RagService}.
 *
 * <p>Ingestion pipeline:
 * <ol>
 *   <li>Parse document (PDF via PagePdfDocumentReader; all others via Tika)</li>
 *   <li>Chunk with {@link TokenTextSplitter}</li>
 *   <li>Embed and store chunks in MongoDB Atlas Vector Store</li>
 *   <li>Persist metadata in {@code knowledge_documents} collection</li>
 * </ol>
 *
 * <p>Query pipeline:
 * <ol>
 *   <li>Retrieve top-K similar chunks from the vector store</li>
 *   <li>Stuff them into a prompt and call the LLM</li>
 *   <li>Return the answer with cited source chunks</li>
 * </ol>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RagServiceImpl implements RagService {

    private final VectorStore vectorStore;
    private final KnowledgeDocumentRepository documentRepository;
    private final ProviderResolver providerResolver;

    private static final String RAG_PROMPT_TEMPLATE = """
            You are a helpful assistant. Answer the question below using ONLY the context provided.
            If the context does not contain enough information to answer confidently, say so clearly.
            Do NOT make up information.

            Context:
            ---
            {context}
            ---

            Question: {question}

            Provide a clear, well-structured answer.
            """;

    // ── Ingest ────────────────────────────────────────────────────────────────

    @Override
    public KnowledgeDocument ingestDocument(MultipartFile file) {
        log.info("ingestDocument() – file={}, size={} bytes", file.getOriginalFilename(), file.getSize());

        KnowledgeDocument record = KnowledgeDocument.builder()
                .filename(file.getOriginalFilename())
                .contentType(file.getContentType())
                .fileSizeBytes(file.getSize())
                .status("PROCESSING")
                .uploadedAt(LocalDateTime.now())
                .build();
        record = documentRepository.save(record);

        try {
            byte[] bytes = file.getBytes();
            List<Document> documents = parseDocument(file.getOriginalFilename(), bytes, file.getContentType());

            // Tag each chunk with the parent document ID
            final String docId = record.getId();
            documents.forEach(d -> d.getMetadata().put("documentId", docId));

            // Chunk
            TokenTextSplitter splitter = new TokenTextSplitter();
            List<Document> chunks = splitter.apply(documents);

            // Embed & store
            vectorStore.accept(chunks);

            // Update record
            record.setChunkCount(chunks.size());
            record.setStatus("INDEXED");
            documentRepository.save(record);
            log.info("ingestDocument() – indexed {} chunks for docId={}", chunks.size(), docId);

        } catch (Exception ex) {
            log.error("ingestDocument() – failed for file={}: {}", file.getOriginalFilename(), ex.getMessage(), ex);
            record.setStatus("FAILED");
            record.setErrorMessage(ex.getMessage());
            documentRepository.save(record);
            throw new AiProviderException("Document ingestion failed: " + ex.getMessage(), ex);
        }

        return record;
    }

    // ── Query ─────────────────────────────────────────────────────────────────

    @Override
    public RagResponse query(RagQueryRequest request) {
        log.debug("query() – question='{}', topK={}, provider={}", request.getQuestion(), request.getTopK(), request.getProvider());

        // 1. Retrieve similar chunks
        List<Document> relevant = vectorStore.similaritySearch(
                SearchRequest.builder().query(request.getQuestion()).topK(request.getTopK()).build()
        );

        if (relevant.isEmpty()) {
            return RagResponse.builder()
                    .answer("No relevant documents found in the knowledge base for your question.")
                    .sources(List.of())
                    .provider(request.getProvider())
                    .timestamp(LocalDateTime.now())
                    .build();
        }

        // 2. Build context string
        String context = relevant.stream()
                .map(Document::getFormattedContent)
                .reduce("", (a, b) -> a + "\n\n" + b);

        // 3. Prompt the LLM
        String prompt = RAG_PROMPT_TEMPLATE
                .replace("{context}", context)
                .replace("{question}", request.getQuestion());

        ChatClient client = providerResolver.resolve(request.getProvider());
        String answer;
        try {
            answer = client.prompt().user(prompt).call().content();
        } catch (Exception ex) {
            log.error("RAG query failed: {}", ex.getMessage(), ex);
            throw new AiProviderException("RAG query failed: " + ex.getMessage(), ex);
        }

        // 4. Build source chunk references
        List<RagResponse.SourceChunk> sources = relevant.stream()
                .map(d -> RagResponse.SourceChunk.builder()
                        .content(d.getFormattedContent())
                        .documentId((String) d.getMetadata().getOrDefault("documentId", "unknown"))
                        .score((double) d.getMetadata().getOrDefault("distance", 0.0))
                        .build())
                .toList();

        return RagResponse.builder()
                .answer(answer)
                .sources(sources)
                .provider(request.getProvider())
                .timestamp(LocalDateTime.now())
                .build();
    }

    // ── List / Delete ─────────────────────────────────────────────────────────

    @Override
    public List<KnowledgeDocument> listDocuments() {
        return documentRepository.findAll();
    }

    @Override
    public void deleteDocument(String documentId) {
        KnowledgeDocument doc = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("KnowledgeDocument", "id", documentId));
        documentRepository.delete(doc);
        log.info("deleteDocument() – deleted record for documentId={}", documentId);
    }

    // ── Private helpers ────────────────────────────────────────────────────────

    private List<Document> parseDocument(String filename, byte[] bytes, String contentType) {
        ByteArrayResource resource = new ByteArrayResource(bytes) {
            @Override
            public String getFilename() {
                return filename;
            }
        };

        boolean isPdf = "application/pdf".equalsIgnoreCase(contentType)
                || (filename != null && filename.toLowerCase().endsWith(".pdf"));

        if (isPdf) {
            PagePdfDocumentReader reader = new PagePdfDocumentReader(resource,
                    PdfDocumentReaderConfig.builder()
                            .withPageExtractedTextFormatter(ExtractedTextFormatter.defaults())
                            .build());
            return reader.get();
        }

        // For Word, plain text, HTML, and other formats use Apache Tika
        TikaDocumentReader reader = new TikaDocumentReader(resource);
        return reader.get();
    }
}
