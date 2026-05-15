package com.strategywiki.copilot.rag.model;

public record SourceInfo(
        Long chunkId,
        Long documentId,
        String documentTitle,
        String sourceUrl,
        Integer chunkIndex,
        Double score
) {
}
