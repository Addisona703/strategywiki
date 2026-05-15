# StrategyWiki Copilot Project Guide

## Project Summary

StrategyWiki Copilot is a strategy game AI assistant focused on two MVP capabilities:

1. Smart Q&A for strategy game knowledge, mechanics, beginner guidance, and playstyle advice.
2. Situation analysis based on the player's current game state, built from structured inputs, internal strategy rules, RAG retrieval, and LLM generation.

The first version targets a Civilization 6 / 4X strategy game style demo. The project should stay intentionally scoped: it is not a full game simulator, full game database, crawler platform, knowledge graph system, or complex admin system.

## Product Documents

Primary project documents:

- `StrategyWiki-Copilot-PRD.md`
- `StrategyWiki-Copilot-Technical-Design.md`

Read both before making architecture or implementation decisions. The PRD defines product scope and MVP goals; the technical design defines module boundaries, database schema, RAG flow, API shape, and implementation order.

## Architecture Principles

Prefer enterprise-grade, maintainable implementation over quick demo code.

Default principles:

- Keep modules cohesive and loosely coupled.
- Keep controller logic thin.
- Do not return persistence entities directly from services or controllers.
- Use DTO / VO / Entity boundaries clearly.
- Use configurable properties instead of hardcoded infrastructure values.
- Add abstractions only when they reduce real coupling or match project direction.
- Avoid giant services, giant controllers, and large nested business `if-else` blocks.

For complex business flow, prefer explicit orchestration and focused domain services. Strategy rules should remain deterministic Java-side logic in the MVP; the LLM should synthesize and explain, not own core business decisions.

## Target Tech Stack

Backend:

- Java 21
- Spring Boot 3.x
- Spring Web
- Spring Validation
- LangChain4j
- MyBatis-Plus as the default explicit persistence layer
- PostgreSQL 16+
- pgvector
- Flyway

Frontend:

- Vue 3
- Vite
- Element Plus
- Axios
- EventSource for SSE
- Markdown rendering where needed

Infrastructure:

- Docker Compose for local PostgreSQL + pgvector
- Flyway for all database schema and seed data changes

## Expected Repository Shape

Planned structure:

```text
StrategyWiki-Copilot
├── strategywiki-backend
├── strategywiki-frontend
├── docs
├── docker-compose.yml
├── README.md
├── AGENTS.md
└── .gitignore
```

The current repository is still in the documentation/bootstrap phase. Do not assume backend or frontend code exists until the directories are created.

## Backend Module Boundaries

Recommended backend modules:

- `common`: unified response, global exception handling, validation errors, shared config.
- `chat`: smart Q&A API and use-case orchestration.
- `situation`: situation analysis API and use-case orchestration.
- `knowledge`: document loading, parsing, cleaning, splitting, embedding ingestion.
- `rag`: retrieval, context trimming, source formatting, prompt construction.
- `rule`: internal strategy rule loading and matching.
- `log`: retrieval and response process logging.
- `feedback`: user like/dislike/comment feedback.
- `ai` or `llm`: model provider abstraction for chat and embedding clients.

Keep AI provider SDK usage behind adapter/service boundaries so business modules are not coupled to a vendor implementation.

Use MyBatis-Plus for backend persistence. Basic CRUD should go through `BaseMapper` / Mapper classes; PostgreSQL-specific JSONB or pgvector queries should be implemented as Mapper custom SQL. Avoid adding raw `JdbcTemplate` repositories unless the user explicitly approves an exception.

## AI / RAG Design Rules

Default RAG flow:

```text
User input
-> optional query rewrite
-> recall / vector retrieval
-> optional rerank
-> context trimming
-> prompt construction
-> LLM generation
-> source attribution
-> logging / feedback
```

For MVP:

- Smart Q&A uses the user question as the retrieval query.
- Situation analysis builds a retrieval query from game, civilization, goal, terrains, neighbor threat, and description.
- Internal strategy rules are matched before prompt construction.
- Only top relevant chunks and top matched rules should enter the prompt.
- If retrieved material is insufficient, the answer should say so instead of inventing details.

Token control defaults from the documents:

```yaml
rag:
  top-k: 5
  max-chunk-chars: 800
  max-context-chars: 4000
  max-rules: 5
  max-history-messages: 4
  answer-max-tokens: 1200
```

## Database Conventions

Use Flyway migrations for every schema or seed-data change. Do not rely on manual database edits.

Core MVP tables:

- `wiki_document`
- `wiki_chunk`
- `strategy_rule`
- `chat_session`
- `chat_message`
- `retrieval_log`
- `user_feedback`

Time fields are standardized as:

- `create_time`
- `update_time`

Some append-only tables may only need `create_time`.

Avoid overusing JSON fields. JSONB is acceptable for metadata, matched rule snapshots, and retrieved chunk snapshots, but fields needed for filtering, joins, or indexing should be normal columns.

Embedding vector dimensions must match the selected embedding model. Do not silently switch embedding models without a migration/reindex plan.

## API Conventions

Use unified responses for normal JSON APIs:

```json
{
  "code": 0,
  "message": "ok",
  "data": {}
}
```

Planned APIs:

- `POST /api/chat`
- `GET /api/chat/stream`
- `POST /api/situation/analyze`
- `POST /api/feedback`

SSE endpoints may use a different streaming event format, but non-streaming APIs should stay consistent.

## MVP Development Order

Prefer this order:

1. Backend skeleton, Docker Compose, Flyway, schema, seed strategy rules.
2. Sample documents and document splitting.
3. Embedding ingestion and retrieval debug endpoint.
4. Chat model integration.
5. Smart Q&A end-to-end flow.
6. Strategy rule matching.
7. Situation analysis end-to-end flow.
8. Frontend pages for home, chat, and situation analysis.
9. SSE, retrieval logs, feedback.
10. README, demo data, screenshots, and resume/interview notes.

## Task Tracking Rules

Maintain the project task plan in `TASK_PLAN.md`.

Task status rules:

- Use `[x]` for completed tasks.
- Use `[ ]` for tasks that have not started.
- Prefix the active task text with `进行中：` while it is being worked on.
- Update `TASK_PLAN.md` immediately when a task is completed.
- For large work items, keep a parent task with focused subtasks instead of a long flat task list.
- Do not mark every task complete at the end of a long effort; update task status incrementally as work progresses.
- After each large task is completed and verified, create a Git commit that records the completed task scope.

## Testing Expectations

At minimum, test:

- Document splitting.
- Strategy rule matching.
- Prompt construction.
- DTO validation.
- Flyway migration execution.
- Retrieval returns expected chunks.
- Situation analysis returns matched rules and sources.

Manual smoke prompts:

- `我是文明新手，这个游戏怎么玩？`
- `德国适合走科技胜利吗？`
- `山脉对学院有什么帮助？`
- `前期怎么防阿兹特克？`

Manual situation smoke case:

```text
德国，科技胜利，45 回合，4 城，山脉和丘陵，邻居阿兹特克，威胁高。
```

Expected result:

- Gives a clear situation judgment.
- Matches at least two strategy rules.
- Returns at least one source document reference.

## Current Bootstrap Notes

- Git repository has been initialized.
- `.gitignore` exists for Java, Node/Vue, IDE, logs, local env files, and local database artifacts.
- No backend or frontend code has been scaffolded yet.
- Do not move the two existing project documents unless the user explicitly asks for repository reorganization.
