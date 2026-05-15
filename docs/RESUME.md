# 简历描述

## 项目名称

StrategyWiki Copilot：策略游戏智能知识库与局势分析助手

## 一句话描述

基于 Spring Boot + PostgreSQL pgvector + RAG 的策略游戏 AI 助手，支持攻略知识库问答和玩家局势分析，并通过内置策略规则、引用来源、检索日志和用户反馈提升回答稳定性与可解释性。

## 项目描述

StrategyWiki Copilot 是一个面向 Civilization 6 / 4X 策略游戏风格场景的 AI 应用项目。系统提供智能问答和局势分析两个核心入口：智能问答基于攻略文档向量检索回答新手入门、游戏机制和路线打法问题；局势分析根据玩家输入的文明、目标路线、回合数、城市数量、地形和邻居威胁等信息，先匹配 Java 侧内置策略规则，再结合 RAG 检索结果生成个性化行动建议，并返回命中规则和引用来源。

## 技术栈

Java 21、Spring Boot 3、Spring Web、Spring Validation、MyBatis-Plus、PostgreSQL、pgvector、Flyway、Vue 3、Vite、Element Plus、Tailwind CSS、Axios、EventSource。

## 职责描述

1. 基于 Spring Boot 设计并实现策略游戏 AI 助手后端服务，拆分 `chat`、`situation`、`knowledge`、`rag`、`rule`、`log`、`feedback`、`ai` 等模块，保持 Controller、Service、Mapper、DTO、Entity 边界清晰。
2. 基于 PostgreSQL + pgvector 实现攻略知识库 RAG 链路，覆盖 Markdown 加载、文本清洗、文档切片、Embedding 生成、向量入库、TopK 语义检索、上下文裁剪和引用来源格式化。
3. 设计并实现局势分析模块，根据玩家输入的文明、目标路线、回合数、城市数量、地形和邻居威胁匹配内置策略规则，再结合攻略资料生成局势判断、行动优先级、科技建议、城市建议、军事建议和风险提醒。
4. 使用 Flyway 管理数据库版本，维护 `wiki_document`、`wiki_chunk`、`strategy_rule`、`chat_session`、`chat_message`、`retrieval_log`、`user_feedback` 等核心表，以及内置策略规则、样例文档元数据和 pgvector 索引迁移脚本。
5. 设计检索日志和用户反馈机制，记录 query、命中规则、召回 chunk、token 用量、响应耗时和用户 like / dislike 反馈，用于后续 bad case 分析和知识库优化。
6. 通过规则预匹配、TopK 控制、chunk 长度限制、上下文裁剪和最大规则数限制控制 Prompt 输入规模，降低 token 成本并提升回答稳定性。
7. 基于 Vue 3 + Element Plus 实现首页、智能问答页和局势分析页，封装 Axios API 客户端、SSE 客户端、Markdown 渲染、引用来源、命中规则和反馈按钮等组件。
8. 编写单元测试和集成测试，覆盖文档切片、规则匹配、Prompt 构造、DTO 参数校验、Flyway Migration、文档入库、向量检索、智能问答和局势分析等关键路径。

## 可量化亮点

- 支持 5 篇内置攻略文档自动入库，实测生成 15 个文档 chunk。
- 局势分析示例可命中 5 条策略规则，并返回 5 个引用来源。
- 默认 RAG TopK 为 5，上下文最大 4000 字符，规则最大 5 条，回答 token 上限 1200。
- 后端默认测试覆盖 24 个测试用例，集成测试覆盖 4 条关键端到端链路。

## 面试关键词

- RAG 检索增强生成
- pgvector 向量检索
- Prompt 上下文裁剪
- Java 侧确定性规则匹配
- Flyway 数据库版本管理
- 检索日志和用户反馈闭环
- SSE 流式接口
- 前后端分离
