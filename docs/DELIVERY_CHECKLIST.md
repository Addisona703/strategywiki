# V0.1 MVP 交付检查

## 产品范围

- [x] 只保留智能问答和局势分析两个前台核心入口。
- [x] 演示场景聚焦 Civilization 6 / 4X 策略游戏风格。
- [x] 不做完整游戏模拟器、复杂后台、全量爬虫或知识图谱平台。

## 后端

- [x] Spring Boot 3 + Java 21 工程可编译。
- [x] 统一响应、全局异常、DTO 校验、CORS 配置已实现。
- [x] MyBatis-Plus Mapper 和实体边界已建立。
- [x] AI Provider 通过 `ChatModelClient` / `EmbeddingModelClient` 抽象隔离。
- [x] `POST /api/chat` 已实现。
- [x] `GET /api/chat/stream` 已实现 SSE 响应格式。
- [x] `POST /api/situation/analyze` 已实现。
- [x] `POST /api/feedback` 已实现。
- [x] `POST /api/knowledge/ingest` 已实现。
- [x] `GET /api/rag/search` 已实现。

## 数据库

- [x] `docker-compose.yml` 提供 PostgreSQL + pgvector。
- [x] Flyway 管理核心 schema。
- [x] Flyway 管理内置策略规则。
- [x] Flyway 管理样例文档元数据。
- [x] Flyway 管理 pgvector 索引。
- [x] Embedding 维度已对齐 DashScope `text-embedding-v3` 的 1024 维。

## RAG 与规则

- [x] 内置 Markdown 文档可加载。
- [x] 文本清洗和文档切片已实现。
- [x] Embedding 生成和向量入库已实现。
- [x] TopK 向量检索已实现。
- [x] 上下文长度控制已实现。
- [x] 引用来源格式化已实现。
- [x] 内置策略规则匹配已实现。
- [x] 局势分析可返回命中规则和引用来源。

## 前端

- [x] Vue 3 + Vite + TypeScript 工程已创建。
- [x] Element Plus、Tailwind CSS、Axios、markdown-it 已集成。
- [x] 首页已实现。
- [x] 智能问答页面已实现。
- [x] 局势分析页面已实现。
- [x] API 客户端和 SSE 客户端已封装。
- [x] 引用来源、命中规则、Markdown、反馈组件已实现。

## 测试与验证

- [x] 文档切片单元测试。
- [x] 规则匹配单元测试。
- [x] Prompt 构造单元测试。
- [x] DTO 参数校验测试。
- [x] Flyway Migration 集成测试。
- [x] 文档入库集成测试。
- [x] 向量检索集成测试。
- [x] 智能问答集成测试。
- [x] 局势分析集成测试。
- [x] 4 个智能问答手动 smoke case 已验证。
- [x] 1 个局势分析手动 smoke case 已验证。

## 文档

- [x] README 已补充。
- [x] 架构图说明已补充。
- [x] 接口说明已补充。
- [x] 简历描述已补充。
- [x] 面试讲解稿已补充。
- [x] 截图说明已补充。
- [x] V0.1 MVP 交付检查已补充。

## 已知后续优化

- [ ] 当前 SSE 接口是完成式回答后按事件推送，后续可接入真正 token-by-token 的 Streaming Chat Model。
- [ ] 后续可增加文档上传、检索日志页面和规则导入。
- [ ] 后续可扩展到更多策略游戏样例。
