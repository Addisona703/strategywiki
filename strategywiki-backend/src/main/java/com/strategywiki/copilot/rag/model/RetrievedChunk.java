package com.strategywiki.copilot.rag.model;

public record RetrievedChunk(
        Long chunkId,
        Long documentId,
        String documentTitle,
        String sourceUrl,
        Integer chunkIndex,
        String title,
        String content,
        Double score
) {
}
