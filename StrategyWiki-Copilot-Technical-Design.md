# StrategyWiki Copilot 技术方案文档

## 1. 文档目的

本文档用于说明 StrategyWiki Copilot 的技术落地方案，承接产品需求文档中的范围定义。

项目第一版只聚焦两个前台能力：

```text
1. 智能问答
2. 局势分析
```

技术方案目标是：

- 明确技术栈。
- 明确系统架构。
- 明确后端模块划分。
- 明确数据库和 Migration 方案。
- 明确 RAG 问答流程。
- 明确局势分析流程。
- 明确接口设计。
- 明确第一版开发顺序。

第一版不追求复杂平台化，不做复杂规则管理后台，不做多游戏完整建模，不做游戏模拟器。

## 2. 技术选型

## 2.1 后端技术栈

| 技术 | 版本建议 | 用途 |
|---|---|---|
| Java | 21 | 后端开发语言 |
| Spring Boot | 3.x | 后端主框架 |
| Spring Web | 3.x | REST API |
| Spring Validation | 3.x | 参数校验 |
| LangChain4j | 最新稳定版 | 大模型调用、Embedding、RAG 编排 |
| PostgreSQL | 16+ | 业务数据库 |
| MyBatis-Plus | 3.5.x Spring Boot 3 Starter | 显式持久层、基础 CRUD、自定义 pgvector SQL |
| pgvector | 与 PostgreSQL 匹配 | 向量存储和相似度检索 |
| Flyway | 10+ | 数据库 Migration |
| Lombok | 最新稳定版 | 简化实体和 DTO |
| Hutool | 最新稳定版 | 常用工具类、文本处理、集合处理、摘要计算等 |
| Jackson | Spring Boot 内置 | JSON 序列化 |
| Knife4j / springdoc-openapi | 可选 | 接口文档 |

## 2.2 前端技术栈

| 技术 | 用途 |
|---|---|
| Vue 3 | 前端框架 |
| Vite | 构建工具 |
| Element Plus | UI 组件库 |
| Tailwind CSS | 原子化样式与页面布局辅助 |
| Axios | HTTP 请求 |
| EventSource | SSE 流式响应 |
| markdown-it | Markdown 渲染，可选 |

## 2.3 数据库与基础设施

| 技术 | 用途 |
|---|---|
| PostgreSQL | 关系数据存储 |
| pgvector | 文档 chunk 向量检索 |
| Docker Compose | 本地一键启动数据库环境 |
| Flyway | 数据库结构和种子数据版本管理 |

## 2.4 AI 模型选择

第一版建议优先支持 DashScope 和 DeepSeek，代码上通过配置和适配层保留后续切换空间。

可选方案：

| 模型来源 | 优点 | 缺点 |
|---|---|---|
| DashScope / 通义千问 | 国内环境友好，中文能力稳定，支持 Chat 与 Embedding | 需要 API Key |
| DeepSeek | 成本较低，中文效果较好，OpenAI 兼容接口接入方便 | 需要 API Key，Embedding 通常需要搭配其他模型 |
| OpenAI | 生态成熟，效果稳定 | 成本和网络环境可能有门槛 |
| Ollama 本地模型 | 无 API 成本，本地可运行 | 机器性能要求高，回答质量不稳定 |

第一版推荐：

```text
Chat Model：优先 DashScope / 通义千问；可切换 DeepSeek
Embedding Model：优先 DashScope Embedding；后续可切换 OpenAI / BGE
```

LangChain4j 作为第一版 AI 集成框架。业务模块不直接依赖模型厂商 SDK，而是通过 Chat Model、Embedding Model 适配层接入 DashScope、DeepSeek 或后续其他模型。

持久层默认使用 MyBatis-Plus。普通表的基础 CRUD 使用 `BaseMapper` / Mapper 类，涉及 PostgreSQL JSONB、pgvector `<=>` 相似度排序、`::vector` 类型转换等数据库特有能力时，使用 Mapper 自定义 SQL，不在 Service 中直接编写 JDBC 访问逻辑。

## 3. 总体架构

## 3.1 系统架构图

```mermaid
flowchart TD
    U["用户"] --> FE["Vue 前端"]
    FE --> API["Spring Boot API"]

    API --> Chat["智能问答模块"]
    API --> Situation["局势分析模块"]
    API --> KB["知识库模块"]
    API --> Rule["内置策略规则模块"]
    API --> Log["日志与反馈模块"]

    KB --> Parser["文档解析与切片"]
    Parser --> Embed["Embedding 模型"]
    Embed --> PGV["PostgreSQL + pgvector"]

    Chat --> Retriever["向量检索"]
    Situation --> Rule
    Situation --> Retriever
    Retriever --> PGV

    Chat --> LLM["Chat Model"]
    Situation --> LLM

    Log --> DB["PostgreSQL"]
    Rule --> DB
```

## 3.2 核心流程

智能问答流程：

```text
用户问题
-> 查询向量库召回攻略片段
-> 组装 Prompt
-> 调用大模型
-> 返回答案和引用来源
-> 记录问答日志和检索日志
```

局势分析流程：

```text
用户提交局势表单
-> 参数标准化
-> 匹配内置策略规则
-> 根据局势生成检索 query
-> 召回相关攻略片段
-> 组装 Prompt
-> 调用大模型
-> 返回局势判断、行动建议、命中规则和引用来源
-> 记录日志
```

## 4. 项目目录结构

建议项目根目录：

```text
StrategyWiki-Copilot
├── strategywiki-backend
├── strategywiki-frontend
├── docs
│   ├── StrategyWiki-Copilot-PRD.md
│   └── StrategyWiki-Copilot-Technical-Design.md
├── docker-compose.yml
└── README.md
```

后端目录建议：

```text
strategywiki-backend
├── src/main/java/com/example/strategywiki
│   ├── StrategyWikiApplication.java
│   ├── common
│   │   ├── response
│   │   ├── exception
│   │   └── config
│   ├── chat
│   │   ├── controller
│   │   ├── service
│   │   └── dto
│   ├── situation
│   │   ├── controller
│   │   ├── service
│   │   └── dto
│   ├── knowledge
│   │   ├── service
│   │   ├── parser
│   │   ├── splitter
│   │   ├── entity
│   │   ├── repository
│   │   └── dto
│   ├── rule
│   │   ├── service
│   │   ├── entity
│   │   ├── repository
│   │   └── dto
│   ├── rag
│   │   ├── service
│   │   ├── retriever
│   │   ├── prompt
│   │   └── dto
│   ├── log
│   │   ├── service
│   │   ├── entity
│   │   └── repository
│   └── feedback
│       ├── controller
│       ├── service
│       ├── entity
│       └── repository
├── src/main/resources
│   ├── application.yml
│   ├── db/migration
│   │   ├── V1__init_schema.sql
│   │   ├── V2__seed_strategy_rules.sql
│   │   ├── V3__seed_sample_documents.sql
│   │   └── V4__add_vector_indexes.sql
│   └── documents
│       ├── civ6-beginner-guide.md
│       ├── civ6-germany-science.md
│       └── civ6-early-defense.md
└── pom.xml
```

前端目录建议：

```text
strategywiki-frontend
├── src
│   ├── api
│   │   └── index.ts
│   ├── router
│   │   └── index.ts
│   ├── views
│   │   ├── HomeView.vue
│   │   ├── ChatView.vue
│   │   └── SituationAnalysisView.vue
│   ├── components
│   │   ├── ChatPanel.vue
│   │   ├── SourceList.vue
│   │   └── SituationForm.vue
│   └── main.ts
├── package.json
└── vite.config.ts
```

## 5. 后端模块设计

## 5.1 common 模块

职责：

- 统一响应结构。
- 全局异常处理。
- 参数校验错误处理。
- 跨域配置。
- 通用工具类。

统一响应示例：

```json
{
  "code": 0,
  "message": "ok",
  "data": {}
}
```

## 5.2 knowledge 知识库模块

职责：

- 加载样例 Markdown 文档。
- 后续支持上传文档。
- 文档清洗。
- 文档切片。
- 文档元信息管理。
- 调用 Embedding 模型。
- 写入 `wiki_chunk` 表和向量字段。

第一版可以先使用 resources/documents 下的 Markdown 文件作为内置知识库。

后续再做上传接口。

## 5.3 rag 模块

职责：

- 封装向量检索。
- 根据 query 查找 TopK 文档片段。
- 控制上下文长度。
- 组装引用来源。
- 提供给智能问答和局势分析复用。

核心服务：

```text
RagRetriever
PromptBuilder
SourceFormatter
```

## 5.4 chat 智能问答模块

职责：

- 接收用户自然语言问题。
- 调用 RAG 检索相关资料。
- 组装智能问答 Prompt。
- 调用 Chat Model。
- 返回答案和引用来源。
- 支持 SSE 流式输出。

## 5.5 situation 局势分析模块

职责：

- 接收结构化局势参数。
- 标准化输入。
- 调用 rule 模块匹配内置策略规则。
- 生成局势检索 query。
- 调用 RAG 检索相关攻略。
- 组装局势分析 Prompt。
- 调用大模型生成分析结果。

## 5.6 rule 内置策略规则模块

职责：

- 从数据库读取内置策略规则。
- 根据局势参数匹配规则。
- 返回命中规则列表。

第一版不做复杂规则管理页面。

规则通过 Flyway seed 脚本初始化。

## 5.7 log 日志模块

职责：

- 记录问答日志。
- 记录检索日志。
- 记录命中规则。
- 记录召回 chunk。
- 记录响应耗时。

第一版可以只记录 `retrieval_log`。

## 5.8 feedback 用户反馈模块

职责：

- 对回答点赞。
- 对回答点踩。
- 填写反馈备注。

第一版可以只做接口和表结构，前端简单按钮即可。

## 6. 数据库设计

## 6.1 表清单

第一版核心表：

```text
wiki_document
wiki_chunk
strategy_rule
chat_session
chat_message
retrieval_log
user_feedback
```

## 6.2 wiki_document

文档元信息表。

```sql
CREATE TABLE wiki_document (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    category VARCHAR(64),
    version VARCHAR(64),
    source_type VARCHAR(64),
    source_url TEXT,
    content_hash VARCHAR(128),
    status VARCHAR(32) NOT NULL DEFAULT 'indexed',
    metadata_json JSONB,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

## 6.3 wiki_chunk

文档切片表。

```sql
CREATE TABLE wiki_chunk (
    id BIGSERIAL PRIMARY KEY,
    document_id BIGINT NOT NULL REFERENCES wiki_document(id),
    chunk_index INT NOT NULL,
    title VARCHAR(255),
    content TEXT NOT NULL,
    token_count INT,
    embedding VECTOR(1536),
    metadata_json JSONB,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

注意：

- `VECTOR(1536)` 取决于 embedding 模型维度。
- 如果使用不同 embedding 模型，需要调整维度。
- 可以先在技术实现中通过配置管理维度。

## 6.4 strategy_rule

内置策略规则表。

```sql
CREATE TABLE strategy_rule (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    scenario VARCHAR(64) NOT NULL,
    priority INT NOT NULL DEFAULT 0,
    conditions_json JSONB NOT NULL,
    actions_json JSONB NOT NULL,
    explanation TEXT,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

## 6.5 chat_session

会话表。

```sql
CREATE TABLE chat_session (
    id VARCHAR(64) PRIMARY KEY,
    title VARCHAR(255),
    summary TEXT,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

## 6.6 chat_message

消息表。

```sql
CREATE TABLE chat_message (
    id BIGSERIAL PRIMARY KEY,
    session_id VARCHAR(64) REFERENCES chat_session(id),
    role VARCHAR(32) NOT NULL,
    content TEXT NOT NULL,
    metadata_json JSONB,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

## 6.7 retrieval_log

检索日志表。

```sql
CREATE TABLE retrieval_log (
    id BIGSERIAL PRIMARY KEY,
    session_id VARCHAR(64),
    message_id BIGINT,
    query TEXT NOT NULL,
    matched_rules_json JSONB,
    retrieved_chunks_json JSONB,
    prompt_tokens INT,
    completion_tokens INT,
    latency_ms BIGINT,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

## 6.8 user_feedback

用户反馈表。

```sql
CREATE TABLE user_feedback (
    id BIGSERIAL PRIMARY KEY,
    message_id BIGINT,
    rating VARCHAR(32) NOT NULL,
    comment TEXT,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

## 7. Flyway Migration 方案

## 7.1 目录规范

```text
src/main/resources/db/migration
├── V1__init_schema.sql
├── V2__seed_strategy_rules.sql
├── V3__seed_sample_documents.sql
└── V4__add_vector_indexes.sql
```

## 7.2 Maven 依赖

```xml
<dependency>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-core</artifactId>
</dependency>

<dependency>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-database-postgresql</artifactId>
</dependency>
```

## 7.3 application.yml 配置

```yaml
spring:
  flyway:
    enabled: true
    locations: classpath:db/migration
    baseline-on-migrate: true
```

## 7.4 V1__init_schema.sql

职责：

- 创建 pgvector 扩展。
- 创建核心表。

建议先写：

```sql
CREATE EXTENSION IF NOT EXISTS vector;
```

然后创建：

```text
wiki_document
wiki_chunk
strategy_rule
chat_session
chat_message
retrieval_log
user_feedback
```

## 7.5 V2__seed_strategy_rules.sql

职责：插入第一批内置策略规则。

示例：

```sql
INSERT INTO strategy_rule
(name, scenario, priority, conditions_json, actions_json, explanation, enabled)
VALUES
(
  '科技胜利山脉学院优先',
  'situation_analysis',
  90,
  '{"goal":"科技胜利","terrains":["山脉"]}',
  '{"recommendations":["优先在山脉附近规划学院"],"risks":["邻居威胁高时不要所有城市同时裸铺学院"]}',
  '科技胜利依赖科研积累，山脉可以提升学院相邻加成。',
  true
);
```

## 7.6 V3__seed_sample_documents.sql

职责：插入样例文档元信息。

如果文档由应用启动时扫描 resources/documents 自动入库，则 V3 可以暂时不写或只插入文档分类配置。

## 7.7 V4__add_vector_indexes.sql

职责：创建向量索引和常用查询索引。

示例：

```sql
CREATE INDEX IF NOT EXISTS idx_wiki_chunk_embedding
ON wiki_chunk USING hnsw (embedding vector_cosine_ops);

CREATE INDEX IF NOT EXISTS idx_wiki_chunk_document_id
ON wiki_chunk(document_id);

CREATE INDEX IF NOT EXISTS idx_strategy_rule_scenario
ON strategy_rule(scenario);
```

注意：HNSW 索引需要 pgvector 版本支持。

如果本地 pgvector 版本不支持，可以先不建向量索引，直接使用顺序扫描完成 MVP。

## 8. API 设计

## 8.1 智能问答

### POST /api/chat

请求：

```json
{
  "sessionId": "chat_001",
  "message": "我是文明新手，这个游戏怎么玩？"
}
```

响应：

```json
{
  "answer": "文明 6 可以理解为一个从远古发展到现代的国家经营游戏...",
  "sources": [
    {
      "documentTitle": "文明6新手入门指南",
      "chunkId": 1,
      "score": 0.82
    }
  ]
}
```

### GET /api/chat/stream

用于 SSE 流式问答。

请求参数：

```text
sessionId=chat_001
message=德国适合走科技胜利吗？
```

响应：

```text
text/event-stream
```

## 8.2 局势分析

### POST /api/situation/analyze

请求：

```json
{
  "game": "文明6",
  "civilization": "德国",
  "goal": "科技胜利",
  "turn": 45,
  "cityCount": 4,
  "terrains": ["山脉", "丘陵"],
  "neighbor": "阿兹特克",
  "neighborThreat": "高",
  "description": "我不知道接下来该补兵还是铺学院"
}
```

响应：

```json
{
  "summary": "你当前是德国科技胜利前期扩张 + 高威胁邻居局势。",
  "priorities": [
    "山脉附近城市优先规划学院",
    "边境城市补弓箭手或城墙",
    "学院之后规划工业区"
  ],
  "risks": [
    "忽视阿兹特克早期军事压力可能拖慢科技节奏"
  ],
  "matchedRules": [
    {
      "name": "科技胜利山脉学院优先",
      "explanation": "科技胜利依赖科研积累，山脉可以提升学院相邻加成。"
    }
  ],
  "sources": [
    {
      "documentTitle": "德国科技胜利攻略",
      "chunkId": 10,
      "score": 0.86
    }
  ]
}
```

## 8.3 用户反馈

### POST /api/feedback

请求：

```json
{
  "messageId": 1001,
  "rating": "like",
  "comment": "回答清楚"
}
```

响应：

```json
{
  "success": true
}
```

## 9. DTO 设计

## 9.1 ChatRequest

```java
public record ChatRequest(
        String sessionId,
        String message
) {}
```

## 9.2 ChatResponse

```java
public record ChatResponse(
        String answer,
        List<SourceInfo> sources
) {}
```

## 9.3 SituationAnalyzeRequest

```java
public record SituationAnalyzeRequest(
        String game,
        String civilization,
        String goal,
        Integer turn,
        Integer cityCount,
        List<String> terrains,
        String neighbor,
        String neighborThreat,
        String description
) {}
```

## 9.4 SituationAnalyzeResponse

```java
public record SituationAnalyzeResponse(
        String summary,
        List<String> priorities,
        List<String> techSuggestions,
        List<String> citySuggestions,
        List<String> militarySuggestions,
        List<String> risks,
        List<MatchedRuleInfo> matchedRules,
        List<SourceInfo> sources
) {}
```

## 9.5 SourceInfo

```java
public record SourceInfo(
        Long chunkId,
        String documentTitle,
        Double score
) {}
```

## 9.6 MatchedRuleInfo

```java
public record MatchedRuleInfo(
        Long ruleId,
        String name,
        String explanation
) {}
```

## 10. RAG 设计

## 10.1 文档入库流程

```text
读取 Markdown 文档
-> 提取标题和正文
-> 按段落 / token 长度切片
-> 生成 embedding
-> 写入 wiki_document 和 wiki_chunk
```

## 10.2 切片策略

第一版建议：

```text
每个 chunk 控制在 500-800 中文字符
chunk 之间可以保留少量 overlap
标题作为 metadata 保存
```

## 10.3 检索策略

智能问答：

```text
query = 用户原始问题
TopK = 5
```

局势分析：

```text
query = 文明 + 目标路线 + 地形 + 邻居威胁 + 补充描述
TopK = 5
```

## 10.4 Prompt 设计

智能问答 Prompt：

```text
你是策略游戏助手。请基于给定资料回答用户问题。
如果资料不足，请说明不确定，不要编造。
回答要清晰、适合玩家理解，并尽量给出可执行建议。

用户问题：{question}

参考资料：
{retrieved_chunks}

请输出：
1. 直接回答
2. 解释原因
3. 如果有必要，给出建议
4. 引用来源
```

局势分析 Prompt：

```text
你是策略游戏局势分析助手。请根据玩家当前局势、命中的策略规则和参考资料，生成下一阶段行动计划。
不要编造资料。涉及不确定信息时请说明。

当前局势：
{analysis_input}

命中规则：
{matched_rules}

参考资料：
{retrieved_chunks}

请输出：
1. 局势判断
2. 未来 20-30 回合优先级
3. 科技建议
4. 城市 / 区域建议
5. 军事建议
6. 风险提醒
7. 引用来源
```

## 11. 内置策略规则匹配

## 11.1 规则存储

规则存储在 `strategy_rule` 表中。

字段：

```text
conditions_json
actions_json
priority
enabled
```

## 11.2 匹配方式

第一版使用 Java 代码做简单匹配。

示例逻辑：

```text
如果 conditions_json.goal 等于 request.goal，则命中。
如果 conditions_json.terrains 中任意一个存在于 request.terrains，则命中。
如果 conditions_json.neighborThreat 等于 request.neighborThreat，则命中。
```

规则匹配不是复杂推理引擎，不做表达式语言，不做动态脚本。

第一版保持简单。

## 11.3 排序

命中后按：

```text
priority DESC
```

只取前 5 条规则进入 Prompt。

## 12. Token 控制方案

## 12.1 控制原则

```text
能用 Java 判断的，不交给 LLM。
能用规则匹配的，不让模型猜。
只把最相关的文档片段和规则交给模型。
```

## 12.2 参数建议

```yaml
rag:
  top-k: 5
  max-chunk-chars: 800
  max-context-chars: 4000
  max-rules: 5
  max-history-messages: 4
  answer-max-tokens: 1200
```

## 12.3 裁剪优先级

如果上下文过长：

```text
1. 保留用户问题 / 局势参数
2. 保留命中规则
3. 保留相似度最高的 chunk
4. 裁剪低分 chunk
5. 丢弃过长 metadata
```

## 13. 前端页面设计

## 13.1 首页

入口：

```text
智能问答
局势分析
```

## 13.2 智能问答页

组件：

```text
ChatPanel
SourceList
FeedbackButtons
```

功能：

- 输入问题。
- 展示回答。
- 展示引用来源。
- 点赞 / 点踩。

## 13.3 局势分析页

组件：

```text
SituationForm
AnalysisResult
SourceList
MatchedRuleList
```

字段：

- 游戏。
- 文明 / 国家。
- 目标路线。
- 当前回合。
- 城市数量。
- 地形特征。
- 邻居对象。
- 邻居威胁。
- 补充描述。

## 14. Docker Compose

第一版 docker-compose 只需要 PostgreSQL + pgvector。

示例：

```yaml
services:
  postgres:
    image: pgvector/pgvector:pg16
    container_name: strategywiki-postgres
    environment:
      POSTGRES_DB: strategywiki
      POSTGRES_USER: strategywiki
      POSTGRES_PASSWORD: strategywiki
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data

volumes:
  postgres_data:
```

## 15. 开发顺序

建议按以下顺序开发：

```text
1. 创建 Spring Boot 项目
2. 创建 Vue 项目
3. 编写 docker-compose.yml
4. 引入 Flyway
5. 编写 V1__init_schema.sql
6. 编写 V2__seed_strategy_rules.sql
7. 准备 Markdown 样例文档
8. 实现文档加载和切片
9. 实现 Embedding 入库
10. 实现智能问答接口
11. 实现智能问答页面
12. 实现规则匹配服务
13. 实现局势分析接口
14. 实现局势分析页面
15. 实现检索日志
16. 实现反馈接口
17. 完善 README 和简历材料
```

## 16. 测试方案

## 16.1 单元测试

重点测试：

- 文档切片。
- 规则匹配。
- Prompt 组装。
- DTO 参数校验。

## 16.2 集成测试

重点测试：

- Flyway migration 是否执行成功。
- 文档是否成功入库。
- 向量检索是否能返回 chunk。
- 智能问答是否能返回引用来源。
- 局势分析是否能命中规则。

## 16.3 手动测试问题

智能问答：

```text
我是文明新手，这个游戏怎么玩？
德国适合走科技胜利吗？
山脉对学院有什么帮助？
前期怎么防阿兹特克？
```

局势分析：

```text
德国，科技胜利，45 回合，4 城，山脉和丘陵，邻居阿兹特克，威胁高。
```

预期：

- 能给出局势判断。
- 能命中至少 2 条规则。
- 能引用至少 1 篇攻略文档。

## 17. 风险与应对

| 风险 | 应对 |
|---|---|
| RAG 回答泛泛 | 准备高质量样例文档，优化 Prompt |
| 局势分析像普通聊天 | 加内置规则，输出命中规则 |
| token 成本过高 | 控制 TopK、chunk 长度和规则数量 |
| pgvector 配置问题 | 使用固定 Docker 镜像 |
| Embedding 维度变化 | 把维度写入配置，migration 里明确说明 |
| 前端耗时 | 页面只做首页、智能问答、局势分析 |
| 项目过度复杂 | 第一版不做复杂后台、不做多游戏完整建模 |

## 18. 后续扩展

V0.2：

- SSE 流式输出。
- 简单文档上传。
- 检索日志页面。
- 用户反馈展示。

V0.3：

- 加入钢铁雄心 4 样例。
- 支持不同游戏的局势表单模板。
- 支持规则 JSON 导入。
- 支持文档批量导入。

V1.0：

- Docker Compose 一键启动完整环境。
- README 完善。
- 项目截图。
- 面试讲解稿。
- 简历描述。

## 19. 最终结论

第一版技术实现要克制：

```text
智能问答 = RAG + Prompt + 引用来源
局势分析 = 表单 + 内置规则 + RAG + Prompt + 引用来源
```

不做复杂规则管理后台，不做复杂知识图谱，不做完整游戏模拟器。

只要把这两条链路跑通，项目就已经具备：

- AI 应用能力。
- RAG 能力。
- Java 后端工程能力。
- Migration 工程规范。
- 可解释局势分析亮点。

这已经足够支撑简历和面试讲解。

