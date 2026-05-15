# 接口说明

## 统一响应

除 SSE 外，普通接口使用统一响应结构：

```json
{
  "code": 0,
  "message": "ok",
  "data": {},
  "timestamp": "2026-05-15T13:00:00Z"
}
```

## GET /api/health

健康检查。

响应：

```json
{
  "code": 0,
  "message": "ok",
  "data": {
    "status": "UP"
  },
  "timestamp": "2026-05-15T13:00:00Z"
}
```

## POST /api/knowledge/ingest

导入 `strategywiki-backend/src/main/resources/documents` 下的内置 Markdown 文档，生成 embedding 并写入 `wiki_document` / `wiki_chunk`。

请求体：无。

响应：

```json
{
  "code": 0,
  "message": "ok",
  "data": {
    "documentCount": 5,
    "chunkCount": 15
  },
  "timestamp": "2026-05-15T13:00:00Z"
}
```

## GET /api/rag/search

RAG 检索调试接口。

Query 参数：

| 参数 | 必填 | 说明 |
|---|---|---|
| `query` | 是 | 检索文本 |

示例：

```powershell
Invoke-RestMethod "http://127.0.0.1:8080/api/rag/search?query=德国科技胜利"
```

响应 `data`：

```json
{
  "query": "德国科技胜利",
  "chunks": [],
  "sources": [],
  "context": "...",
  "embeddingModel": {
    "provider": "dashscope",
    "model": "text-embedding-v3"
  }
}
```

## POST /api/chat

智能问答接口。

请求：

```json
{
  "sessionId": "chat_demo_001",
  "message": "德国适合走科技胜利吗？"
}
```

字段约束：

| 字段 | 必填 | 约束 |
|---|---|---|
| `sessionId` | 否 | 最大 64 字符；为空时后端生成 |
| `message` | 是 | 非空，最大 1000 字符 |

响应 `data`：

```json
{
  "sessionId": "chat_demo_001",
  "messageId": 1002,
  "answer": "适合。德国的生产力优势可以支撑科技胜利所需的区域建设...",
  "chatModel": {
    "provider": "dashscope",
    "model": "qwen-plus-latest"
  },
  "embeddingModel": {
    "provider": "dashscope",
    "model": "text-embedding-v3"
  },
  "sources": [
    {
      "chunkId": 10,
      "documentId": 2,
      "documentTitle": "德国科技胜利攻略",
      "sourceUrl": "classpath:documents/civ6-germany-science.md",
      "chunkIndex": 0,
      "score": 0.86
    }
  ]
}
```

## GET /api/chat/stream

SSE 智能问答接口。当前实现会在后端完成一次问答后，以 SSE 事件推送 `meta`、`answer`、`sources` 和 `done`。它保留了前端流式消费格式，后续可以替换为真正 token-by-token 的模型流式输出。

Query 参数：

| 参数 | 必填 | 约束 |
|---|---|---|
| `sessionId` | 否 | 最大 64 字符 |
| `message` | 是 | 非空，最大 1000 字符 |

事件：

```text
event: meta
data: {"sessionId":"chat_xxx","messageId":1002,"chatModel":{},"embeddingModel":{}}

event: answer
data: 回答正文

event: sources
data: [{"chunkId":10,"documentTitle":"德国科技胜利攻略"}]

event: done
data: [DONE]
```

## POST /api/situation/analyze

局势分析接口。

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

字段约束：

| 字段 | 必填 | 约束 |
|---|---|---|
| `game` | 是 | 最大 64 字符 |
| `civilization` | 是 | 最大 64 字符 |
| `goal` | 是 | 最大 64 字符 |
| `turn` | 否 | 1 到 1000 |
| `cityCount` | 否 | 1 到 200 |
| `terrains` | 是 | 至少 1 项，最多 12 项，单项最大 32 字符 |
| `neighbor` | 否 | 最大 64 字符 |
| `neighborThreat` | 否 | 最大 32 字符 |
| `description` | 否 | 最大 1000 字符 |

响应 `data`：

```json
{
  "sessionId": "chat_xxx",
  "messageId": 1004,
  "summary": "德国科技胜利前期扩张 + 高威胁邻居局势。",
  "priorities": ["山脉附近城市优先规划学院"],
  "techSuggestions": ["围绕科技胜利补学院和科研建筑"],
  "citySuggestions": ["保持扩张节奏并规划工业区"],
  "militarySuggestions": ["边境城市补远程单位或城墙"],
  "risks": ["忽视阿兹特克早期军事压力会拖慢科技节奏"],
  "answer": "完整自然语言分析正文...",
  "chatModel": {
    "provider": "dashscope",
    "model": "qwen-plus-latest"
  },
  "embeddingModel": {
    "provider": "dashscope",
    "model": "text-embedding-v3"
  },
  "matchedRules": [
    {
      "ruleId": 1,
      "name": "科技胜利山脉学院优先",
      "priority": 90,
      "explanation": "科技胜利依赖科研积累，山脉可以提升学院相邻加成。",
      "recommendations": ["优先在山脉附近规划学院"],
      "risks": ["邻居威胁高时不要所有城市同时裸铺学院"]
    }
  ],
  "sources": [
    {
      "chunkId": 10,
      "documentId": 2,
      "documentTitle": "德国科技胜利攻略",
      "sourceUrl": "classpath:documents/civ6-germany-science.md",
      "chunkIndex": 0,
      "score": 0.86
    }
  ]
}
```

## POST /api/feedback

提交用户反馈。反馈只能绑定到已持久化的助手消息。

请求：

```json
{
  "messageId": 1002,
  "rating": "like",
  "comment": "回答清楚"
}
```

字段约束：

| 字段 | 必填 | 约束 |
|---|---|---|
| `messageId` | 是 | 助手消息 ID |
| `rating` | 是 | 只能是 `like` 或 `dislike` |
| `comment` | 否 | 最大 500 字符 |

响应 `data`：

```json
{
  "feedbackId": 1,
  "messageId": 1002,
  "rating": "like",
  "success": true
}
```

## 错误响应

参数校验失败会返回非 0 `code`，并在 `data` 中包含字段错误信息。业务错误例如对不存在的 `messageId` 提交反馈，也会返回非 0 `code` 和错误说明。
