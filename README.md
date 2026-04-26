# 🤖 Spring Boot AI Demo Application

An **enterprise-grade** Spring Boot application showcasing multi-provider AI features using [Spring AI](https://docs.spring.io/spring-ai/reference/). Built with Java 21, Spring Boot 3.4.x, and MongoDB Atlas for persistence and vector storage.

---

## ✨ Features

| Feature | Description | Provider |
|---|---|---|
| **Chat / Conversational AI** | Multi-turn conversations with full history persisted in MongoDB | OpenAI · Anthropic · Ollama |
| **Streaming** | Real-time token streaming via Server-Sent Events (SSE) | OpenAI · Anthropic · Ollama |
| **Text Summarization** | SHORT / MEDIUM / DETAILED verbosity levels | OpenAI · Anthropic · Ollama |
| **RAG** | Retrieval Augmented Generation – ingest PDFs/DOCX/TXT and query them | OpenAI + MongoDB Atlas |
| **Image Analysis** | Vision/multimodal understanding via GPT-4o | OpenAI |
| **Embeddings** | Generate high-dimensional float vectors from text | OpenAI |
| **Vector Search** | Semantic similarity search against MongoDB Atlas Vector Store | OpenAI + MongoDB Atlas |

---

## 🧰 Tech Stack

- **Java 21** (LTS)
- **Spring Boot 3.4.5**
- **Spring AI 1.0.0** – OpenAI, Anthropic, Ollama adapters
- **MongoDB** – chat session history + document metadata
- **MongoDB Atlas Vector Store** – embeddings & similarity search
- **Lombok** – boilerplate reduction
- **Springdoc OpenAPI 2.x** – Swagger UI
- **JUnit 5 + Mockito** – unit tests
- **Maven** – build tool

---

## 📁 Project Structure

```
spring-boot-ai-demo/
├── src/
│   ├── main/
│   │   ├── java/com/demo/ai/
│   │   │   ├── SpringBootAiDemoApplication.java   # Entry point
│   │   │   ├── config/
│   │   │   │   ├── AiConfig.java                  # ChatClient beans (OpenAI, Anthropic, Ollama)
│   │   │   │   ├── MongoConfig.java               # MongoDB configuration
│   │   │   │   └── OpenApiConfig.java             # Swagger / OpenAPI 3
│   │   │   ├── controller/
│   │   │   │   ├── ChatController.java            # Chat + Streaming endpoints
│   │   │   │   ├── SummarizeController.java       # Summarization endpoint
│   │   │   │   ├── RagController.java             # RAG – ingest + query
│   │   │   │   ├── EmbeddingController.java       # Embedding + Vector search
│   │   │   │   └── ImageAnalysisController.java   # Vision / image analysis
│   │   │   ├── dto/
│   │   │   │   ├── request/                       # ChatRequest, SummarizeRequest, etc.
│   │   │   │   └── response/                      # ChatResponse, RagResponse, etc.
│   │   │   ├── exception/
│   │   │   │   ├── AiProviderException.java
│   │   │   │   ├── ResourceNotFoundException.java
│   │   │   │   └── GlobalExceptionHandler.java    # Centralised error handling
│   │   │   ├── model/
│   │   │   │   ├── AiProvider.java                # OPENAI | ANTHROPIC | OLLAMA
│   │   │   │   ├── ChatSession.java               # MongoDB document
│   │   │   │   └── KnowledgeDocument.java         # RAG document metadata
│   │   │   ├── repository/
│   │   │   │   ├── ChatSessionRepository.java
│   │   │   │   └── KnowledgeDocumentRepository.java
│   │   │   ├── service/
│   │   │   │   ├── ChatService.java               # Interface
│   │   │   │   ├── SummarizeService.java
│   │   │   │   ├── RagService.java
│   │   │   │   ├── EmbeddingService.java
│   │   │   │   ├── ImageAnalysisService.java
│   │   │   │   └── impl/                          # Implementations
│   │   │   └── util/
│   │   │       └── ProviderResolver.java          # Resolves ChatClient by provider
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       ├── java/com/demo/ai/
│       │   ├── controller/                        # @WebMvcTest controller tests - Commented 
│       │   └── service/                           # @ExtendWith(MockitoExtension) service tests - Commented 
│       └── resources/
│           └── application-test.properties
├── .gitignore
├── pom.xml
└── README.md
```

---

## ⚙️ Prerequisites

| Tool | Version |
|---|---|
| Java | 21+ |
| Maven | 3.9+ |
| MongoDB | 7.x (local or Atlas) |
| Ollama | Latest (optional, for local models) |

---

## 🔑 Environment Variables

Copy and export the following before running:

```bash
export OPENAI_API_KEY=sk-.......
export ANTHROPIC_API_KEY=sk-ant-.......
```

> ⚠️ **Never commit API keys**. They are loaded from environment variables, not from `application.properties`.

---

## 🚀 Build & Run

### Run locally

```bash
# Clone
git clone https://github.com/rahul-ghadge/spring-boot-ai-demo.git
cd spring-boot-ai-demo

# Set env vars (see above)
export OPENAI_API_KEY=sk-.......
export ANTHROPIC_API_KEY=sk-ant-.......

# Run
mvn spring-boot:run
```

### Build JAR

```bash
mvn clean install -DskipTests
java -jar target/spring-boot-ai-demo-1.0.0-SNAPSHOT.jar
```

### Run tests

```bash
mvn test
```

---

## 🌐 API Endpoints

Once running, visit **Swagger UI**: http://localhost:8080/swagger-ui.html

### Chat / Conversational AI

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/v1/chat` | Send a message, get a complete reply |
| `POST` | `/api/v1/chat/stream` | Streaming response (SSE) |
| `GET` | `/api/v1/chat/sessions` | List all chat sessions |
| `GET` | `/api/v1/chat/sessions/{sessionId}` | Get session by ID |
| `DELETE` | `/api/v1/chat/sessions/{sessionId}` | Delete a session |

**Sample request:**
```json
POST /api/v1/chat
{
  "sessionId": "my-session-001",
  "message": "Explain the concept of RAG in AI.",
  "provider": "OPENAI"
}
```

---

### Summarization

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/v1/summarize` | Summarize text |

**Sample request:**
```json
POST /api/v1/summarize
{
  "text": "Your long article text goes here...",
  "summaryLength": "MEDIUM",
  "provider": "ANTHROPIC"
}
```

---

### RAG – Retrieval Augmented Generation

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/v1/rag/documents` | Upload & ingest a document (multipart/form-data) |
| `GET` | `/api/v1/rag/documents` | List all ingested documents |
| `DELETE` | `/api/v1/rag/documents/{id}` | Delete a document record |
| `POST` | `/api/v1/rag/query` | Query the knowledge base |

**Ingest a PDF:**
```bash
curl -X POST http://localhost:8080/api/v1/rag/documents \
  -F "file=@/path/to/document.pdf"
```

**Query:**
```json
POST /api/v1/rag/query
{
  "question": "What are the key findings in the document?",
  "topK": 4,
  "provider": "OPENAI"
}
```

---

### Embeddings & Vector Search

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/v1/embeddings/generate` | Generate an embedding vector |
| `POST` | `/api/v1/embeddings/search` | Semantic similarity search |

---

### Image Analysis (Vision)

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/v1/images/analyze` | Analyse an uploaded image (multipart) |
| `POST` | `/api/v1/images/analyze-url` | Analyse an image by public URL |

**Upload & analyze:**
```bash
curl -X POST http://localhost:8080/api/v1/images/analyze \
  -F "image=@/path/to/photo.jpg" \
  -F "prompt=What objects are in this image?"
```

---

## 🗃️ MongoDB Atlas Vector Store Setup

1. Create a free [MongoDB Atlas](https://www.mongodb.com/cloud/atlas) cluster.
2. Create a database named `spring_boot_ai_demo`.
3. Create a **Search Index** on the `ai_vector_store` collection:

```json
{
  "fields": [
    {
      "type": "vector",
      "path": "embedding",
      "numDimensions": 1536,
      "similarity": "cosine"
    }
  ]
}
```

4. Update `application.properties` with your Atlas connection string.

---

## 🏗️ MongoDB Collections

| Collection | Purpose |
|---|---|
| `chat_sessions` | Persists multi-turn conversation history |
| `knowledge_documents` | Metadata for RAG-ingested documents |
| `ai_vector_store` | Embedding vectors (managed by Spring AI) |

---

## 🔭 Monitoring

| URL | Description |
|---|---|
| http://localhost:8080/actuator/health | Health check |
| http://localhost:8080/actuator/info | App info |
| http://localhost:8080/actuator/metrics | Metrics |

---

## 🐳 Docker (optional)

```dockerfile
FROM eclipse-temurin:21-jre
COPY target/spring-boot-ai-demo-1.0.0-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

```bash
docker build -t spring-boot-ai-demo .
docker run -p 8080:8080 \
  -e OPENAI_API_KEY=sk-... \
  -e ANTHROPIC_API_KEY=sk-ant-... \
  spring-boot-ai-demo
```

---
