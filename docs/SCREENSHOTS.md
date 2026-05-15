# 项目截图

截图目录：

```text
images/
```

当前仓库已有一张视觉资产：

![Strategy map](../images/b8276ff7-24db-4736-b066-47e5f8c18e4f.png)

建议交付截图清单：

1. 首页：展示 StrategyWiki Copilot 标题、能力概览、智能问答入口、局势分析入口。
2. 智能问答页：展示一个问题、回答正文、引用来源、模型信息和反馈按钮。
3. 局势分析页：展示表单、局势分析结果、命中规则和引用来源。
4. 后端接口截图：`POST /api/chat` 或 `POST /api/situation/analyze` 返回 `code=0` 的响应。
5. 数据库截图：`wiki_chunk`、`strategy_rule` 或 `retrieval_log` 中的样例数据。

推荐演示输入：

智能问答：

```text
德国适合走科技胜利吗？
```

局势分析：

```text
德国，科技胜利，45 回合，4 城，山脉和丘陵，邻居阿兹特克，威胁高。
```

当前 Task 9 已完成真实手动冒烟验证：

- 内置文档入库成功，生成 5 个 document 和 15 个 chunk。
- 4 个智能问答 smoke case 均返回 `code=0`、assistant message id 和 5 个来源。
- 局势分析 smoke case 返回 `code=0`、assistant message id、5 条命中规则和 5 个来源。
