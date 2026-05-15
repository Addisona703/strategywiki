# Progress

## 2026-05-15 Task 4

- Started Task 4: AI Provider and RAG foundation.
- Read project guide, task plan, technical design RAG sections, backend configuration, and database schema.
- Added AI provider abstractions and HTTP adapters for DashScope Chat, DashScope Embedding, and DeepSeek Chat.
- Added `resources/documents` folder with `.gitkeep` only, per user request.
- Added Markdown loading, text cleaning, document splitting, knowledge ingestion, vector chunk repository, RAG retrieval, source formatting, and debug/search endpoints.
- Added unit tests for document splitting and context trimming.
- Verification note: `.\\mvnw.cmd test` failed because the project does not include a Maven Wrapper.
- Verification note: `mvn test` started but failed before compiling project code because local Java is OpenJDK 17 and the project requires Java 21 (`--release 21` unsupported).
- Updated `TASK_PLAN.md` to mark Task 4 coding subtasks complete and leave manual sample document content unchecked.
- Replaced the temporary `JdbcTemplate` repositories with MyBatis-Plus entities and mapper interfaces. `wiki_document` uses `BaseMapper`; `wiki_chunk` uses `BaseMapper` plus custom annotated SQL for pgvector insert/search.
- Updated PRD, technical design, AGENTS, and task plan to make MyBatis-Plus the explicit persistence-layer choice.
- Verification note: reran `mvn test`; Maven resolved `mybatis-plus-spring-boot3-starter:3.5.15`, then failed at Java compilation for the same environment reason: local JDK is 17 while the project uses `--release 21`.
- User added the five sample strategy Markdown files under `strategywiki-backend/src/main/resources/documents`. Filenames match the seeded `source_url` values and files are readable.
- Updated `TASK_PLAN.md` to mark the sample document preparation subtasks and Task 4 as no longer in progress.
- Environment update: Maven now uses JDK 21 (`D:\environment\jdks\ms-21.0.9`). `mvn test` completed successfully with 3 tests passing.

## 2026-05-15 Task 5

- Started Task 5: Smart Q&A.
- Added chat DTOs, prompt builder, chat service, and REST/SSE controller for `POST /api/chat` and `GET /api/chat/stream`.
- Reused the existing RAG retriever and chat model abstraction so chat flow is: request validation -> session/message persistence -> RAG search -> prompt construction -> chat model generation -> sources + answer response.
- Added chat session/message entities and MyBatis-Plus mappers.
- Added retrieval log entity, mapper, and service; smart Q&A now records retrieved chunks, token usage when provided by the model, latency, session id, and answer message id.
- Updated source formatting to include chunk-level source ids in addition to document metadata.
- Added `ChatPromptBuilderTest` for prompt construction behavior.
- Verification: `mvn test` completed successfully with 5 tests passing.
- Correction after user review: replaced the earlier hand-written HTTP AI provider adapters with LangChain4j-backed adapters.
- `AiClientConfig` now builds DashScope chat/embedding through LangChain4j `QwenChatModel` and `QwenEmbeddingModel`; DeepSeek chat now uses LangChain4j `OpenAiChatModel` with its OpenAI-compatible base URL.
- Deleted the old HTTP adapter implementations so the active AI provider path is actually LangChain4j.
- Added a recent-message context window from `chat_message` into `ChatService`, so multi-turn context is now assembled from persisted history before calling the LangChain4j-backed chat client.
- Verification after correction: `mvn test` completed successfully with 5 tests passing.
- Updated `TASK_PLAN.md` to explicitly require LangChain4j for completed and future AI-related work: AI provider, embedding generation, RAG query embedding, smart Q&A model calls, memory/history handling, future streaming, situation analysis, logs, tests, README, and delivery documentation.
- Updated `application.yml` to explicitly declare `strategywiki.ai.framework: langchain4j`, LangChain4j model class names for DashScope/DeepSeek providers, RAG embedding framework, database-window memory settings, and future streaming settings.
- Updated `AiProviderProperties` and `RagProperties` to bind the new LangChain4j framework/memory/streaming/model-class configuration instead of leaving it as documentation-only YAML.
- Verification after configuration update: `mvn test` completed successfully with 5 tests passing.
- User requested rollback to the pre-LangChain4j implementation state.
- Rolled back the LangChain4j-backed provider changes: restored hand-written HTTP AI provider adapters, removed LangChain4j-backed adapter classes, removed LangChain4j-specific framework/memory/streaming/model-class YAML fields, restored property classes and tests, and removed the recent-message LangChain4j message conversion window from chat.
- Updated `TASK_PLAN.md` back to the prior non-LangChain4j-explicit task wording.
- Verification after rollback: `mvn test` completed successfully with 5 tests passing.

## 2026-05-15 Task 6

- Started Task 6: built-in strategy rules and situation analysis.
- Added `rule` module with `StrategyRuleEntity`, `StrategyRuleMapper`, `SituationFacts`, `MatchedRule`, and `StrategyRuleMatcher`.
- Rule matching now reads enabled `situation_analysis` rules, parses `conditions_json` and `actions_json`, matches string, list-overlap, turn, and city-count conditions, preserves priority ordering from SQL, and limits matched rules with `strategywiki.rag.max-rules`.
- Added `situation` module DTOs, request normalization, retrieval query generation, prompt construction, response assembly, service orchestration, and `POST /api/situation/analyze`.
- Situation analysis flow now performs normalization -> rule matching -> RAG retrieval -> prompt assembly -> Chat Model call -> structured response with summary, recommendations, risks, matched rules, and sources.
- Extended retrieval logging so situation analysis records matched rules, retrieved chunks, token usage when provided, and latency.
- Added unit tests for strategy rule matching and situation prompt construction.
- Verification: `mvn test` completed successfully with 8 tests passing.

## 2026-05-15 Task 7

- Started Task 7: feedback and logs.
- Confirmed retrieval logs already cover Task 7 fields through Task 5 and Task 6: query, matched rules, retrieved chunks, latency, and token usage when providers return token counts.
- Added `feedback` module with `UserFeedbackEntity`, `UserFeedbackMapper`, `FeedbackRequest`, `FeedbackResponse`, `FeedbackService`, and `FeedbackController`.
- Implemented `POST /api/feedback` with `like` / `dislike` ratings, optional comments, assistant-message validation, and reuse of the existing `user_feedback` table.
- Added feedback service tests for success, missing message, and rejecting feedback on user messages.
- Added feedback DTO validation tests for allowed ratings, invalid ratings, long comments, and missing message id.
- Verification: `mvn test` completed successfully with 14 tests passing.

## 2026-05-15 Task 8

- Started Task 8: frontend engineering.
- Attempted to run the `ui-ux-pro-max` design-system helper, but the installed skill `scripts` entry points to a missing relative path. Used the skill's design, accessibility, responsive, and form guidance manually.
- Created `strategywiki-frontend` with Vue 3, Vite, Element Plus, Tailwind CSS, Axios, markdown-it, and Vue Router.
- Added frontend routing, API response unwrapping, `POST /api/chat`, `GET /api/chat/stream` EventSource client, `POST /api/situation/analyze`, and `POST /api/feedback` wrappers.
- Implemented the home view, smart Q&A workspace, situation analysis workspace, source list, feedback controls, matched-rule list, markdown rendering, and structured analysis result components.
- Reused the existing strategy map image as a first-viewport visual asset through `public/strategy-map.png`.
- Verification: first `npm.cmd install` failed because npm tried to write the default user cache outside the workspace; retried successfully with `npm.cmd install --cache .npm-cache`.
- Verification: first frontend build failed due a missing TypeScript `@` path alias and an unavailable Element Plus `Shield` icon; fixed with `tsconfig` paths and `Lock` icon.
- Verification: `npm.cmd run build` completed successfully. Vite reported large chunk warnings from Element Plus, but the build succeeded.
- Verification: started Vite through a persistent Node process and confirmed `http://127.0.0.1:5173` returns HTTP 200.
- Browser plugin note: the in-app browser runtime setup timed out twice while initializing, so visual browser verification could not be completed in this session.

## 2026-05-15 Task 9

- Started Task 9: testing and verification.
- Added DTO validation tests for `ChatRequest` and `SituationAnalyzeRequest`.
- Added `BackendIntegrationTest` behind the `STRATEGYWIKI_RUN_INTEGRATION_TESTS=true` gate. The integration test covers Flyway migration validation, built-in document ingestion, vector retrieval, smart Q&A persistence/logging, and situation analysis rule/source/logging behavior with mocked AI clients.
- Added `application-integration.yml` so integration tests can use explicit test database settings while keeping normal unit tests lightweight.
- Added error logging in `GlobalExceptionHandler` so backend 500s produce stack traces during manual verification.
- Verification: `mvn test` completed successfully with 24 tests run, 0 failures, 0 errors, and 4 integration tests skipped by default.
- Verification: `STRATEGYWIKI_RUN_INTEGRATION_TESTS=true mvn test "-Dtest=com.strategywiki.copilot.integration.BackendIntegrationTest"` completed successfully with 4 integration tests passing.
- Manual smoke issue: `/api/knowledge/ingest` returned 500 when using the real DashScope embedding model. Root cause was `text-embedding-v3` returning 1024-dimensional vectors while `wiki_chunk.embedding` was originally `VECTOR(1536)`.
- Fixed the embedding dimension mismatch with `V5__align_dashscope_embedding_dimensions.sql`, defaulted `strategywiki.rag.embedding-dimensions` to 1024, and added explicit embedding dimension validation before insert/search.
- Verification after fix: real `/api/knowledge/ingest` completed successfully with 5 documents and 15 chunks.
- Manual smart Q&A smoke tests all returned `code=0`, assistant message ids, and 5 sources each for:
  - `我是文明新手，这个游戏怎么玩？`
  - `德国适合走科技胜利吗？`
  - `山脉对学院有什么帮助？`
  - `前期怎么防阿兹特克？`
- Manual situation analysis smoke test returned `code=0`, an assistant message id, 5 matched rules, and 5 sources for `德国，科技胜利，45 回合，4 城，山脉和丘陵，邻居阿兹特克，威胁高。`
- Updated `TASK_PLAN.md` to mark Task 9 complete.

## 2026-05-15 Task 10

- Started Task 10: documentation and delivery materials.
- Read `TASK_PLAN.md`, `progress.md`, `findings.md`, PRD, technical design, backend configuration, frontend package metadata, Docker Compose, DTOs, controllers, and API response models.
- Marked README work as the active Task 10 item.
- Added `README.md` with project overview, tech stack, startup steps, environment variables, demo data, endpoints, verification commands, and delivery material links.
- Added delivery docs under `docs/`: architecture, API reference, resume text, interview script, screenshot notes, and V0.1 delivery checklist.
- Verification: `mvn test` completed successfully with 24 tests run, 0 failures, 0 errors, and 4 integration tests skipped by default.
- Verification: `npm.cmd run build` completed successfully. Vite/Rollup reported existing large chunk and third-party pure annotation warnings, but the production build succeeded.
- Screenshot note: local frontend returned HTTP 200 at `http://127.0.0.1:5173`, but no usable Playwright/browser runtime was available in the current tool environment. `docs/SCREENSHOTS.md` records the screenshot checklist, existing image asset, and verified smoke-test evidence.
- Updated `TASK_PLAN.md` to mark Task 10 complete.
