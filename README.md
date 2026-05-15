# StrategyWiki Copilot

StrategyWiki Copilot 是一个面向策略游戏玩家的 AI 知识库与局势分析助手。V0.1 MVP 聚焦 Civilization 6 / 4X 策略游戏风格演示，提供两类核心能力：

1. 智能问答：用户直接询问新手入门、游戏机制、文明打法、区域规划和防御建议，系统基于攻略知识库检索并生成带引用来源的回答。
2. 局势分析：用户提交当前对局状态，系统先匹配确定性的内置策略规则，再结合 RAG 召回资料生成下一阶段行动建议。

项目定位是一个可演示、可扩展、适合简历和面试讲解的 Java + AI 应用项目。它不是完整游戏模拟器、全量 Wiki 爬虫、复杂后台管理系统或知识图谱平台。

## 功能概览

- 首页：提供智能问答和局势分析两个入口。
- 智能问答：支持普通 JSON 问答、SSE 流式接口、引用来源、模型信息和用户反馈。
- 局势分析：支持游戏、文明、目标路线、回合、城市数量、地形、邻居威胁和补充描述等结构化输入。
- RAG 检索：内置 Markdown 攻略文档加载、清洗、切片、Embedding 入库、TopK 向量检索、上下文裁剪和来源格式化。
- 规则匹配：局势分析前置匹配内置策略规则，提升建议稳定性。
- 日志反馈：记录检索 query、命中规则、召回 chunk、token 用量和响应耗时；支持点赞、点踩和备注反馈。
- 数据库治理：使用 Flyway 管理表结构、种子规则、样例文档元数据和 pgvector 索引。

## 技术栈

后端：

- Java 21
- Spring Boot 3.3
- Spring Web
- Spring Validation
- MyBatis-Plus
- PostgreSQL 16+
- pgvector
- Flyway
- Hutool
- LangChain4j 依赖保留在工程中，当前 AI Provider 通过后端适配层封装 DashScope / DeepSeek HTTP 兼容接口

前端：

- Vue 3
- Vite
- TypeScript
- Element Plus
- Tailwind CSS
- Axios
- EventSource
- markdown-it

基础设施：

- Docker Compose
- PostgreSQL + pgvector 镜像

## 目录结构

```text
StrategyWiki-Copilot
├── strategywiki-backend
│   ├── src/main/java/com/strategywiki/copilot
│   │   ├── ai
│   │   ├── chat
│   │   ├── common
│   │   ├── feedback
│   │   ├── knowledge
│   │   ├── log
│   │   ├── rag
│   │   ├── rule
│   │   └── situation
│   └── src/main/resources
│       ├── db/migration
│       └── documents
├── strategywiki-frontend
│   └── src
│       ├── api
│       ├── components
│       ├── router
│       ├── styles
│       └── views
├── docs
├── docker-compose.yml
├── TASK_PLAN.md
├── StrategyWiki-Copilot-PRD.md
└── StrategyWiki-Copilot-Technical-Design.md
```

## 本地启动

### 1. 环境要求

- JDK 21
- Maven 3.9+
- Node.js 18+
- npm 9+
- Docker Desktop 或兼容 Docker Compose 的本地环境

### 2. 启动数据库

```powershell
docker compose up -d
```

默认数据库信息：

```text
Host: localhost
Port: 5432
Database: strategywiki
Username: strategywiki
Password: strategywiki
```

后端默认配置也支持通过环境变量覆盖数据库连接。当前 `application.yml` 的默认用户名和密码是 `postgres` / `123456`，如果直接使用本仓库的 `docker-compose.yml`，建议在启动后端前显式设置下面的变量：

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/strategywiki"
$env:DB_USERNAME="strategywiki"
$env:DB_PASSWORD="strategywiki"
```

### 3. 配置 AI Provider

DashScope 是默认 Chat 和 Embedding Provider。至少需要配置 DashScope API Key：

```powershell
$env:DASHSCOPE_API_KEY="your_dashscope_api_key"
```

可选切换 DeepSeek 作为 Chat Provider：

```powershell
$env:AI_CHAT_PROVIDER="deepseek"
$env:DEEPSEEK_API_KEY="your_deepseek_api_key"
```

Embedding 默认使用 DashScope `text-embedding-v3`。当前项目已按实测结果将向量维度配置为 1024，并通过 `V5__align_dashscope_embedding_dimensions.sql` 对齐 pgvector 字段。

### 4. 启动后端

```powershell
cd strategywiki-backend
mvn spring-boot:run
```

后端默认监听：

```text
http://127.0.0.1:8080
```

健康检查：

```powershell
Invoke-RestMethod http://127.0.0.1:8080/api/health
```

### 5. 初始化内置知识库

后端启动后执行一次内置文档入库：

```powershell
Invoke-RestMethod -Method Post http://127.0.0.1:8080/api/knowledge/ingest
```

成功时会返回类似：

```json
{
  "code": 0,
  "message": "ok",
  "data": {
    "documentCount": 5,
    "chunkCount": 15
  }
}
```

### 6. 启动前端

```powershell
cd strategywiki-frontend
npm install
npm run dev
```

前端默认监听：

```text
http://127.0.0.1:5173
```

Vite 已配置 `/api` 代理到 `http://127.0.0.1:8080`。

## 环境变量

| 变量 | 默认值 | 说明 |
|---|---|---|
| `SERVER_PORT` | `8080` | 后端端口 |
| `DB_URL` | `jdbc:postgresql://localhost:5432/strategywiki` | PostgreSQL JDBC 地址 |
| `DB_USERNAME` | `postgres` | 数据库用户名 |
| `DB_PASSWORD` | `123456` | 数据库密码 |
| `FLYWAY_ENABLED` | `true` | 是否启用 Flyway |
| `FRONTEND_ORIGIN` | `http://localhost:5173` | CORS 允许来源 |
| `RAG_TOP_K` | `5` | 向量检索 TopK |
| `RAG_MAX_CHUNK_CHARS` | `800` | 单个 chunk 最大字符数 |
| `RAG_MAX_CONTEXT_CHARS` | `4000` | Prompt 上下文最大字符数 |
| `RAG_MAX_RULES` | `5` | 局势分析进入 Prompt 的最大规则数 |
| `RAG_MAX_HISTORY_MESSAGES` | `4` | 多轮上下文历史消息窗口 |
| `RAG_ANSWER_MAX_TOKENS` | `1200` | 模型回答 token 上限 |
| `RAG_EMBEDDING_DIMENSIONS` | `1024` | Embedding 向量维度 |
| `KNOWLEDGE_DOCUMENTS_LOCATION` | `classpath*:documents/*.md` | 内置文档扫描路径 |
| `AI_CHAT_PROVIDER` | `dashscope` | Chat Provider，可选 `dashscope` / `deepseek` |
| `AI_EMBEDDING_PROVIDER` | `dashscope` | Embedding Provider |
| `DASHSCOPE_BASE_URL` | `https://dashscope.aliyuncs.com/compatible-mode/v1` | DashScope OpenAI 兼容地址 |
| `DASHSCOPE_API_KEY` | 无 | DashScope API Key |
| `DASHSCOPE_CHAT_MODEL` | `qwen-plus-latest` | DashScope Chat 模型 |
| `DASHSCOPE_EMBEDDING_MODEL` | `text-embedding-v3` | DashScope Embedding 模型 |
| `DEEPSEEK_BASE_URL` | `https://api.deepseek.com` | DeepSeek API 地址 |
| `DEEPSEEK_API_KEY` | 空 | DeepSeek API Key |
| `DEEPSEEK_CHAT_MODEL` | `deepseek-chat` | DeepSeek Chat 模型 |

## 演示数据

内置攻略文档位于：

```text
strategywiki-backend/src/main/resources/documents
```

当前包含：

- `civ6-beginner-guide.md`
- `civ6-germany-science.md`
- `civ6-campus-mountain-adjacency.md`
- `civ6-early-defense.md`
- `civ6-district-industrial-zone.md`

内置策略规则由 Flyway 脚本初始化：

```text
strategywiki-backend/src/main/resources/db/migration/V2__seed_strategy_rules.sql
```

## 常用接口

- `GET /api/health`：健康检查
- `POST /api/knowledge/ingest`：导入内置 Markdown 文档
- `GET /api/rag/search?query=...`：RAG 检索调试
- `POST /api/chat`：智能问答
- `GET /api/chat/stream?message=...`：SSE 智能问答
- `POST /api/situation/analyze`：局势分析
- `POST /api/feedback`：用户反馈

完整接口说明见 [docs/API.md](docs/API.md)。

## 验证

后端单元测试：

```powershell
cd strategywiki-backend
mvn test
```

集成测试需要本地 PostgreSQL + pgvector 可用：

```powershell
cd strategywiki-backend
$env:STRATEGYWIKI_RUN_INTEGRATION_TESTS="true"
mvn test "-Dtest=com.strategywiki.copilot.integration.BackendIntegrationTest"
```

前端构建：

```powershell
cd strategywiki-frontend
npm run build
```

已验证记录见 [progress.md](progress.md)。

## 手动 Smoke 测试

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

期望结果：

- 智能问答返回 `code=0`、回答、模型信息和引用来源。
- 局势分析返回 `code=0`、局势判断、行动建议、风险提醒、命中规则和引用来源。
- 检索日志写入 `retrieval_log`。
- 对返回的 assistant `messageId` 可以提交点赞或点踩反馈。

## 交付材料

- 架构说明：[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)
- 接口说明：[docs/API.md](docs/API.md)
- 简历描述：[docs/RESUME.md](docs/RESUME.md)
- 面试讲解稿：[docs/INTERVIEW_SCRIPT.md](docs/INTERVIEW_SCRIPT.md)
- 截图说明：[docs/SCREENSHOTS.md](docs/SCREENSHOTS.md)
- V0.1 交付检查：[docs/DELIVERY_CHECKLIST.md](docs/DELIVERY_CHECKLIST.md)

## 后续规划

- 接入真正 token-by-token 的流式模型输出。
- 增加文档上传和文档管理能力。
- 增加检索日志查看页面。
- 增加更多游戏样例和规则集。
- 将规则配置扩展为 JSON 导入或后台管理。
