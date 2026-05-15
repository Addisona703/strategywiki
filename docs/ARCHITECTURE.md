# 架构说明

## 设计目标

StrategyWiki Copilot V0.1 的架构目标是跑通两条最核心的 AI 应用链路：

1. 智能问答：用户问题 -> RAG 检索 -> Prompt 构造 -> LLM 生成 -> 引用来源。
2. 局势分析：结构化局势 -> 策略规则匹配 -> RAG 检索 -> Prompt 构造 -> LLM 生成 -> 规则与来源可解释输出。

系统刻意保持边界克制：不做完整游戏模拟器、不做复杂规则后台、不做全量爬虫，也不把大模型当成业务决策引擎。

## 总体架构

```mermaid
flowchart TD
    User["玩家"] --> Frontend["Vue 3 前端"]
    Frontend --> Api["Spring Boot API"]

    Api --> Chat["chat 智能问答"]
    Api --> Situation["situation 局势分析"]
    Api --> Knowledge["knowledge 知识库入库"]
    Api --> Rag["rag 检索与上下文"]
    Api --> Rule["rule 策略规则"]
    Api --> Feedback["feedback 用户反馈"]
    Api --> Log["log 检索日志"]

    Knowledge --> Loader["Markdown 加载"]
    Loader --> Splitter["清洗与切片"]
    Splitter --> Embedding["Embedding Provider"]
    Embedding --> PgVector["PostgreSQL + pgvector"]

    Chat --> Rag
    Situation --> Rule
    Situation --> Rag
    Rag --> PgVector

    Chat --> ChatModel["Chat Provider"]
    Situation --> ChatModel

    Log --> Postgres["PostgreSQL"]
    Feedback --> Postgres
    Rule --> Postgres
```

## 后端模块边界

| 模块 | 职责 |
|---|---|
| `common` | 统一响应、异常处理、CORS、配置属性 |
| `ai` | Chat / Embedding Provider 抽象与适配 |
| `knowledge` | 内置 Markdown 文档加载、清洗、切片、Embedding 入库 |
| `rag` | 查询向量化、TopK 检索、上下文裁剪、引用来源格式化 |
| `chat` | 智能问答编排、会话与消息持久化、SSE 接口 |
| `rule` | 读取并匹配启用的内置策略规则 |
| `situation` | 局势参数标准化、规则匹配、检索 query 构造、Prompt 构造、响应组装 |
| `log` | 检索日志记录 |
| `feedback` | 用户点赞、点踩和备注反馈 |

## 智能问答流程

```mermaid
sequenceDiagram
    participant U as 用户
    participant FE as Vue 前端
    participant C as ChatController
    participant CS as ChatService
    participant R as RagRetriever
    participant AI as ChatModelClient
    participant DB as PostgreSQL

    U->>FE: 输入问题
    FE->>C: POST /api/chat
    C->>CS: 校验并调用问答服务
    CS->>DB: 保存用户消息
    CS->>R: 使用问题执行 RAG 检索
    R->>AI: 生成 query embedding
    R->>DB: pgvector TopK 检索 chunk
    R-->>CS: 返回上下文与来源
    CS->>AI: 发送 Prompt
    AI-->>CS: 返回模型回答
    CS->>DB: 保存助手消息与检索日志
    CS-->>C: ChatResponse
    C-->>FE: 统一响应
```

## 局势分析流程

```mermaid
sequenceDiagram
    participant U as 用户
    participant FE as Vue 前端
    participant S as SituationAnalysisService
    participant Rule as StrategyRuleMatcher
    participant R as RagRetriever
    participant AI as ChatModelClient
    participant DB as PostgreSQL

    U->>FE: 填写局势表单
    FE->>S: POST /api/situation/analyze
    S->>S: 参数标准化
    S->>Rule: 匹配内置策略规则
    Rule->>DB: 查询启用规则
    Rule-->>S: 返回按优先级排序的命中规则
    S->>R: 构造局势检索 query
    R->>DB: 向量检索攻略 chunk
    S->>AI: 发送局势 + 规则 + 资料 Prompt
    AI-->>S: 返回分析回答
    S->>DB: 保存消息与检索日志
    S-->>FE: 结构化分析结果
```

## 数据模型

核心表由 Flyway 管理：

- `wiki_document`：攻略文档元信息。
- `wiki_chunk`：文档切片、向量、chunk 元数据。
- `strategy_rule`：内置策略规则。
- `chat_session`：对话会话。
- `chat_message`：用户与助手消息。
- `retrieval_log`：检索过程日志。
- `user_feedback`：用户反馈。

## RAG 上下文控制

默认参数：

```yaml
strategywiki:
  rag:
    top-k: 5
    max-chunk-chars: 800
    max-context-chars: 4000
    max-rules: 5
    max-history-messages: 4
    answer-max-tokens: 1200
    embedding-dimensions: 1024
```

控制原则：

- 智能问答直接用用户问题作为检索 query。
- 局势分析用游戏、文明、目标、地形、邻居威胁和描述组合检索 query。
- 只将最相关的 chunk 和最高优先级的命中规则放入 Prompt。
- 资料不足时 Prompt 要求模型说明不确定，不编造。

## 可扩展方向

- 新增游戏：增加攻略文档、规则数据和局势表单选项，尽量不新增专属 Java 实体。
- 新增模型：实现 `ChatModelClient` 或 `EmbeddingModelClient` 适配。
- 新增规则能力：扩展 `conditions_json` 支持的字段或引入规则导入机制。
- 新增运营能力：在现有 `retrieval_log` 和 `user_feedback` 基础上做 bad case 分析页面。
