# StrategyWiki Copilot Task Plan

## 状态约定

- [x] 已完成
- [ ] 未开始
- [ ] 进行中：当前正在执行

## 1. 项目初始化与文档基线

- [x] 初始化 Git 仓库
- [x] 新增 `.gitignore`
- [x] 新增 `AGENTS.md` 项目协作指南
- [x] 修复 PRD 与技术设计文档中的时间字段命名一致性
- [x] 更新技术设计文档中的技术选型
  - [x] 后端 AI 框架明确为 LangChain4j
  - [x] 后端新增 Hutool
  - [x] 前端新增 Tailwind CSS
  - [x] AI 模型优先 DashScope / 通义千问与 DeepSeek
- [x] 建立任务计划文档并维护任务状态

## 2. 后端基础工程

- [x] 创建 `strategywiki-backend` Spring Boot 3 工程
  - [x] 配置 Java 21
  - [x] 配置 Maven 项目结构
  - [x] 添加 Spring Web、Validation、Lombok、Hutool、Jackson
  - [x] 添加 PostgreSQL、Flyway、LangChain4j 相关依赖
  - [x] 添加 MyBatis-Plus Spring Boot 3 持久层依赖
- [x] 实现 `common` 基础模块
  - [x] 统一响应结构
  - [x] 全局异常处理
  - [x] 参数校验错误处理
  - [x] 跨域配置
- [x] 编写后端基础配置
  - [x] `application.yml`
  - [x] 数据库连接配置
  - [x] Flyway 配置
  - [x] RAG 参数配置
  - [x] AI Provider 参数配置

## 3. 数据库与基础设施

- [x] 编写 `docker-compose.yml`
  - [x] PostgreSQL 16+
  - [x] pgvector 镜像
  - [x] 本地数据库账号、密码、库名
  - [x] 数据卷配置
- [x] 编写 Flyway Migration
  - [x] `V1__init_schema.sql`
  - [x] `V2__seed_strategy_rules.sql`
  - [x] `V3__seed_sample_documents.sql`
  - [x] `V4__add_vector_indexes.sql`
- [x] 创建核心数据库表
  - [x] `wiki_document`
  - [x] `wiki_chunk`
  - [x] `strategy_rule`
  - [x] `chat_session`
  - [x] `chat_message`
  - [x] `retrieval_log`
  - [x] `user_feedback`
- [x] 初始化第一批内置策略规则
- [x] 验证 Flyway 可以成功执行

## 4. AI Provider 与 RAG 基础能力

- [x] 实现 AI Provider 适配层
  - [x] Chat Model 抽象
  - [x] Embedding Model 抽象
  - [x] DashScope / 通义千问 Chat 接入
  - [x] DashScope Embedding 接入
  - [x] DeepSeek Chat 接入
- [x] 准备样例攻略文档
  - [x] 建立 `strategywiki-backend/src/main/resources/documents` 目录
  - [x] 文明 6 新手入门指南
  - [x] 德国科技胜利攻略
  - [x] 学院与山脉相邻加成说明
  - [x] 前期高威胁邻居防御指南
  - [x] 区域规划与工业区指南
- [x] 实现知识库入库链路
  - [x] Markdown 文档加载
  - [x] 文本清洗
  - [x] 文档切片
  - [x] 文档元信息保存
  - [x] Embedding 生成
  - [x] chunk 向量入库
- [x] 实现 RAG 检索基础能力
  - [x] TopK 向量检索
  - [x] 上下文长度控制
  - [x] 引用来源格式化
  - [x] 检索调试接口

## 5. 智能问答

- [x] 实现智能问答 DTO
  - [x] `ChatRequest`
  - [x] `ChatResponse`
  - [x] `SourceInfo`
- [x] 实现智能问答 Prompt 模板
- [x] 实现 `POST /api/chat`
  - [x] 接收用户问题
  - [x] 执行 RAG 检索
  - [x] 组装 Prompt
  - [x] 调用 Chat Model
  - [x] 返回答案和引用来源
- [x] 实现 `GET /api/chat/stream`
  - [x] SSE 响应结构
  - [x] 流式调用适配
  - [x] 前端消费格式约定
- [x] 记录智能问答日志

## 6. 内置策略规则与局势分析

- [x] 实现规则模块
  - [x] 读取启用的策略规则
  - [x] 解析 `conditions_json`
  - [x] 匹配局势参数
  - [x] 按优先级排序
  - [x] 限制进入 Prompt 的规则数量
- [x] 实现局势分析 DTO
  - [x] `SituationAnalyzeRequest`
  - [x] `SituationAnalyzeResponse`
  - [x] `MatchedRuleInfo`
- [x] 实现局势分析流程
  - [x] 参数标准化
  - [x] 规则匹配
  - [x] 局势检索 query 生成
  - [x] RAG 检索
  - [x] 局势分析 Prompt 组装
  - [x] 调用 Chat Model
- [x] 实现 `POST /api/situation/analyze`
- [x] 返回局势判断、行动建议、风险提醒、命中规则和引用来源
- [x] 记录局势分析日志

## 7. 反馈与日志

- [x] 实现检索日志记录
  - [x] query
  - [x] matched rules
  - [x] retrieved chunks
  - [x] latency
  - [x] token usage
- [x] 实现用户反馈模块
  - [x] `POST /api/feedback`
  - [x] 点赞
  - [x] 点踩
  - [x] 反馈备注

## 8. 前端工程

- [x] 创建 `strategywiki-frontend` Vue 3 工程
  - [x] Vite
  - [x] Element Plus
  - [x] Tailwind CSS
  - [x] Axios
  - [x] markdown-it
- [x] 实现前端基础结构
  - [x] 路由
  - [x] API 封装
  - [x] SSE 客户端封装
  - [x] 全局样式
- [x] 实现首页
  - [x] `HomeView.vue`
  - [x] 智能问答入口
  - [x] 局势分析入口
- [x] 实现智能问答页面
  - [x] `ChatView.vue`
  - [x] `ChatPanel`
  - [x] `SourceList`
  - [x] `FeedbackButtons`
- [x] 实现局势分析页面
  - [x] `SituationAnalysisView.vue`
  - [x] `SituationForm`
  - [x] `AnalysisResult`
  - [x] `MatchedRuleList`
  - [x] `SourceList`

## 9. 测试与验证

- [x] 编写单元测试
  - [x] 文档切片
  - [x] 规则匹配
  - [x] Prompt 组装
  - [x] DTO 参数校验
- [x] 编写集成测试
  - [x] Flyway Migration
  - [x] 文档入库
  - [x] 向量检索
  - [x] 智能问答
  - [x] 局势分析
- [x] 执行手动智能问答测试
  - [x] `我是文明新手，这个游戏怎么玩？`
  - [x] `德国适合走科技胜利吗？`
  - [x] `山脉对学院有什么帮助？`
  - [x] `前期怎么防阿兹特克？`
- [x] 执行手动局势分析测试
  - [x] `德国，科技胜利，45 回合，4 城，山脉和丘陵，邻居阿兹特克，威胁高。`

## 10. 文档与交付

- [x] 完善 README
  - [x] 项目介绍
  - [x] 技术栈
  - [x] 本地启动方式
  - [x] 环境变量说明
  - [x] 演示数据说明
- [x] 补充架构图说明
- [x] 补充接口说明
- [x] 补充简历描述
- [x] 补充面试讲解稿
- [x] 准备项目截图
- [x] 完成 V0.1 MVP 交付检查
