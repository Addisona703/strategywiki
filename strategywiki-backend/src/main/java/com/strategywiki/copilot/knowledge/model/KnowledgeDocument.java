package com.strategywiki.copilot.knowledge.model;

public record KnowledgeDocument(
        String title,
        String content,
        String sourceUrl,
        String contentHash
) {
}
