package com.strategywiki.copilot.knowledge.model;

public record DocumentChunkDraft(
        int chunkIndex,
        String title,
        String content,
        int tokenCount
) {
}
