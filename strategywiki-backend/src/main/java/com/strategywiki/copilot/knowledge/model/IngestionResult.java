package com.strategywiki.copilot.knowledge.model;

public record IngestionResult(
        int documentCount,
        int chunkCount
) {
}
