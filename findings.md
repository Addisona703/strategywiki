# Findings

## 2026-05-15 Task 4

- `strategywiki-backend` currently has only the Spring Boot skeleton, common response/exception/config code, application config, and Flyway migrations.
- `V3__seed_sample_documents.sql` already inserts five pending sample document metadata rows whose `source_url` values point to `classpath:documents/*.md`.
- Technical design says MVP can load built-in Markdown from `resources/documents`, then clean, split, embed, save chunks, and expose reusable RAG retrieval.
- User explicitly asked not to generate sample strategy document content. Only the document folder should be prepared for manual files.
- Follow-up correction: project documentation already preferred MyBatis-Plus or an explicit persistence layer. User asked to use MyBatis-Plus; persistence should be MyBatis-Plus by default, with pgvector SQL implemented as Mapper custom SQL.

## 2026-05-15 Task 5

- Existing RAG code already provides the smart Q&A retrieval input needed for chat: `RagSearchResponse` includes the original query, trimmed chunks, formatted sources, and prompt-ready context.
- The active AI provider implementation must use LangChain4j, not hand-written Java HTTP clients, because the project goal is an AI-framework-based agent/RAG application.
- Current corrected AI provider path: DashScope chat uses LangChain4j `QwenChatModel`; DashScope embedding uses LangChain4j `QwenEmbeddingModel`; DeepSeek chat uses LangChain4j `OpenAiChatModel` configured with the DeepSeek base URL.
- Existing AI abstraction is synchronous only (`ChatModelClient.generate`). The SSE endpoint currently adapts the completed answer into `meta`, `answer`, `sources`, and `done` events; true token-by-token provider streaming should be added by introducing LangChain4j `StreamingChatModel`.
- JSONB insert paths need explicit `::jsonb` casts in custom MyBatis mapper SQL; this pattern is now used for chat message metadata and retrieval log payloads.
- Planning rule: every future AI-related task must explicitly state and preserve the LangChain4j integration path. Business abstractions are acceptable only when their implementations delegate to LangChain4j model/memory/streaming abstractions rather than bypassing the framework.
- Memory rule: complete business history belongs in `chat_session` / `chat_message`; model context memory can be implemented through a bounded DB-backed history window or LangChain4j `ChatMemory` / `ChatMemoryStore`, but must not replace complete history persistence.
- Configuration rule: LangChain4j usage must be visible in `application.yml` and bound property classes, not only in code or task plan text. Provider config should name the LangChain4j model class path where practical.
- Rollback note: user requested returning to the pre-LangChain4j implementation state. Active backend AI provider code is again the hand-written HTTP adapter path (`OpenAiCompatibleChatModelClient`, `DashScopeChatModelClient`, `DeepSeekChatModelClient`, `DashScopeEmbeddingModelClient`), and LangChain4j-specific config fields were removed from active YAML/property classes.

## 2026-05-15 Task 6

- `strategy_rule.conditions_json` currently supports these MVP condition keys: `game`, `civilization`, `goal`, `neighbor`, `neighborThreat`, `terrains`, `weaknesses`, `minTurn`, `maxTurn`, `minCityCount`, and `maxCityCount`.
- List conditions such as `terrains` and `weaknesses` match by overlap, while scalar conditions match by normalized exact text.
- Situation analysis creates a dedicated chat session with a generated `chat_` id and stores both the user situation summary and assistant answer in the existing chat message tables.
- The structured `priorities`, `techSuggestions`, `citySuggestions`, `militarySuggestions`, and `risks` fields are assembled from matched rule actions; the full natural-language analysis remains in `answer`.

## 2026-05-15 Task 7

- Feedback is intentionally tied to `chat_message.id`; the service only accepts feedback for persisted `assistant` messages.
- `FeedbackRequest.rating` currently accepts only `like` and `dislike`, matching the MVP scope in the task plan.
- Retrieval log support now spans both smart Q&A and situation analysis. Smart Q&A writes empty matched rules; situation analysis writes matched rule snapshots plus retrieved chunk snapshots.

## 2026-05-15 Task 8

- Frontend API wrappers assume the backend unified response shape `{ code, message, data }` and unwrap `data` in an Axios response interceptor.
- `GET /api/chat/stream` emits `meta`, `answer`, `sources`, and `done`; the frontend SSE client maps those events into chat state.
- The frontend uses `/api` as a Vite proxy target to `http://127.0.0.1:8080`, so local backend and frontend can run without hardcoded browser-facing backend URLs.
- The home page uses `public/strategy-map.png`, copied from the existing repository image asset.

## 2026-05-15 Task 9

- Real DashScope `text-embedding-v3` calls returned 1024-dimensional vectors in the current environment.
- The original `wiki_chunk.embedding VECTOR(1536)` schema caused real ingestion to fail with pgvector error `expected 1536 dimensions, not 1024`.
- Existing Flyway migrations must not be edited after they have been applied. The initial attempted V1 edit caused checksum mismatch; the correct fix is a new V5 migration that clears stale embeddings, alters the column to `VECTOR(1024)`, and rebuilds the HNSW index.
- Integration tests should keep using mocked AI clients for deterministic automation. Real provider calls are better covered by explicit manual smoke tests because they depend on network, credentials, model availability, and provider behavior.

## 2026-05-15 Task 10

- Delivery documentation should describe the active AI provider state accurately: the project keeps LangChain4j dependencies in `pom.xml`, while the currently active provider implementation is the adapter interface plus DashScope / DeepSeek HTTP-compatible clients.
- The repository's `docker-compose.yml` database user/password is `strategywiki` / `strategywiki`, while `application.yml` defaults remain `postgres` / `123456`; README startup steps should tell local users to set `DB_USERNAME` and `DB_PASSWORD` when using the bundled Compose file.
- Frontend local server was already reachable at `http://127.0.0.1:5173` during Task 10, but the available bundled Node runtime lacked a complete Playwright install, so actual browser screenshots could not be captured with the current toolset.
